import { afterEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, within } from '@testing-library/react';
import { AuthApiError } from '../auth/api';
import { learningContentApi, type LearningReview, type LearningRevision } from './learning';
import { UnitRevisionReview } from './UnitRevisionReview';

afterEach(() => { cleanup(); vi.restoreAllMocks(); });

const ID = '11111111-1111-4111-8111-111111111111';
const provenance = (componentKey: string) => ({ componentKey, authorName: 'Fixture author', sourceKind: 'original' as const,
  referenceNote: 'self-authored fixture', rightsBasis: 'author-owned', licenseCode: 'fixture-only', attribution: 'Fixture credit' });
function reviewAt(status: LearningRevision['status'], version = 1): LearningReview {
  return {
    revision: { unitId: 'unit-1', unitRevisionId: ID, activityRevisionId: 'activity-1', status, version },
    pairRevisionId: 'pair-1', titleEn: 'Self-introduction', objectiveEn: 'Introduce yourself in Japanese',
    promptEn: 'Choose the natural Japanese sentence for: I am a student.',
    explanationEn: 'Use は to mark the topic and です for a polite statement.',
    options: [{ id: 'o1', text: '私は学生です。', correct: true }, { id: 'o2', text: '私は先生です。', correct: false },
      { id: 'o3', text: '学生は私です。', correct: false }],
    provenance: ['title', 'objective', 'prompt', 'explanation', 'option:o1', 'option:o2', 'option:o3'].map(provenance),
    rightsConfirmed: status === 'approved' || status === 'published',
  };
}
async function open() {
  render(<UnitRevisionReview />);
  fireEvent.change(screen.getByRole('textbox', { name: 'Unit revision ID' }), { target: { value: ` ${ID} ` } });
  fireEvent.click(screen.getByRole('button', { name: 'Load unit revision' }));
}

test('empty state before any revision is loaded; load is disabled without an ID', () => {
  render(<UnitRevisionReview />);
  expect(screen.getByText('No unit revision loaded yet.')).toBeTruthy();
  expect(screen.getByRole('button', { name: 'Load unit revision' })).toHaveProperty('disabled', true);
});

test('loading state is announced while the revision is fetched', async () => {
  let resolve: (value: LearningReview) => void = () => {};
  vi.spyOn(learningContentApi, 'review').mockReturnValue(new Promise(done => { resolve = done; }));
  await open();
  expect(screen.getByRole('status').textContent).toBe('Loading revision…');
  expect(screen.getByRole('button', { name: 'Load unit revision' })).toHaveProperty('disabled', true);
  resolve(reviewAt('draft'));
  expect(await screen.findByText('Revision loaded.')).toBeTruthy();
});

test('draft shows every component, the correct option, provenance and Japanese with lang="ja"; Editor submits', async () => {
  const review = vi.spyOn(learningContentApi, 'review').mockResolvedValueOnce(reviewAt('draft'))
    .mockResolvedValueOnce(reviewAt('in_review', 2));
  const submit = vi.spyOn(learningContentApi, 'submit').mockResolvedValue(reviewAt('in_review', 2).revision);
  await open();
  expect(await screen.findByText('Draft')).toBeTruthy();
  expect(review).toHaveBeenCalledWith(ID);
  expect(screen.getByText('Self-introduction')).toBeTruthy();
  expect(screen.getByText('Introduce yourself in Japanese')).toBeTruthy();
  const options = screen.getAllByRole('listitem');
  expect(options).toHaveLength(3);
  expect(within(options[0]).getByText('(correct answer)')).toBeTruthy();
  expect(within(options[1]).queryByText('(correct answer)')).toBeNull();
  for (const japanese of ['私は学生です。', '私は先生です。', 'は', 'です']) {
    expect(screen.getAllByText(japanese).every(node => node.getAttribute('lang') === 'ja')).toBe(true);
  }
  const rows = within(screen.getByRole('table')).getAllByRole('row');
  expect(rows).toHaveLength(8);
  expect(within(rows[5]).getByRole('rowheader').textContent).toBe('Option 1');
  expect(screen.queryByRole('button', { name: 'Approve' })).toBeNull();
  expect(screen.queryByRole('button', { name: 'Publish' })).toBeNull();

  fireEvent.click(screen.getByRole('button', { name: 'Submit for review' }));
  expect(await screen.findByText('Submitted for review.')).toBeTruthy();
  expect(submit).toHaveBeenCalledWith(reviewAt('draft').revision);
  expect(screen.getByText('In review')).toBeTruthy();
});

test('in review: Approve stays disabled until the Publisher confirms rights, then sends rightsConfirmed', async () => {
  vi.spyOn(learningContentApi, 'review').mockResolvedValueOnce(reviewAt('in_review', 2))
    .mockResolvedValueOnce(reviewAt('approved', 3));
  const approve = vi.spyOn(learningContentApi, 'approve').mockResolvedValue(reviewAt('approved', 3).revision);
  await open();
  const button = await screen.findByRole('button', { name: 'Approve' });
  expect(button).toHaveProperty('disabled', true);
  expect(screen.queryByRole('button', { name: 'Submit for review' })).toBeNull();
  fireEvent.click(screen.getByRole('checkbox', { name: 'I checked source rights and attribution' }));
  expect(button).toHaveProperty('disabled', false);
  fireEvent.click(button);
  expect(await screen.findByText('Approved.')).toBeTruthy();
  expect(approve).toHaveBeenCalledWith(reviewAt('in_review', 2).revision, true);
  expect(screen.getByRole('button', { name: 'Publish' })).toBeTruthy();
});

test('approved: Publisher publishes; published shows no further actions', async () => {
  vi.spyOn(learningContentApi, 'review').mockResolvedValueOnce(reviewAt('approved', 3))
    .mockResolvedValueOnce(reviewAt('published', 4));
  const publish = vi.spyOn(learningContentApi, 'publish').mockResolvedValue(reviewAt('published', 4).revision);
  await open();
  fireEvent.click(await screen.findByRole('button', { name: 'Publish' }));
  expect(await screen.findByText('Published.')).toBeTruthy();
  expect(publish).toHaveBeenCalledWith(reviewAt('approved', 3).revision);
  expect(screen.getByText(/Learners can see this revision/)).toBeTruthy();
  for (const name of ['Submit for review', 'Approve', 'Publish']) expect(screen.queryByRole('button', { name })).toBeNull();
});

test.each([
  [400, 'RIGHTS_NOT_CONFIRMED', 'Confirm that you checked source rights'],
  [400, 'INVALID_JSON', 'Check the revision ID'],
  [403, 'SELF_APPROVAL_FORBIDDEN', 'A different Publisher must approve it'],
  [403, 'FORBIDDEN', 'You do not have permission'],
  [403, 'PUBLICATION_NOT_CONFIGURED', 'turned off in this environment'],
  [409, 'STALE_REVIEW', 'Reload it before trying again'],
  [409, 'PAIR_REVISION_NOT_PUBLISHED', 'Publish the linked vocabulary pair'],
  [503, 'DEPENDENCY_UNAVAILABLE', 'see whether your action was saved'],
])('action error %i %s keeps the revision and offers a reload', async (status, code, copy) => {
  vi.spyOn(learningContentApi, 'review').mockResolvedValueOnce(reviewAt('in_review', 2))
    .mockResolvedValueOnce(reviewAt('in_review', 2));
  vi.spyOn(learningContentApi, 'approve').mockRejectedValue(new AuthApiError(code, status));
  await open();
  fireEvent.click(await screen.findByRole('checkbox', { name: 'I checked source rights and attribution' }));
  fireEvent.click(screen.getByRole('button', { name: 'Approve' }));
  expect((await screen.findByRole('alert')).textContent).toContain(copy);
  expect(screen.getByRole('alert').textContent).not.toContain(code);
  expect(screen.getByText('In review')).toBeTruthy();
  fireEvent.click(screen.getByRole('button', { name: 'Reload revision' }));
  expect(await screen.findByText('Revision reloaded.')).toBeTruthy();
  expect(screen.queryByRole('alert')).toBeNull();
});

test.each([
  [new AuthApiError('UNIT_REVISION_NOT_FOUND', 404), 'No unit revision has this ID'],
  [new TypeError('Failed to fetch'), 'Check your connection'],
])('load error shows recovery copy and no stale content', async (failure, copy) => {
  vi.spyOn(learningContentApi, 'review').mockRejectedValue(failure);
  await open();
  expect((await screen.findByRole('alert')).textContent).toContain(copy);
  expect(screen.queryByRole('table')).toBeNull();
  expect(screen.queryByText('No unit revision loaded yet.')).toBeNull();
});
