import { useState } from 'react';
import { AuthApiError } from '../auth/api';
import { MixedLanguageText } from '../learning/MixedLanguageText';
import { learningContentApi, type LearningReview, type LearningRevision } from './learning';

const statusLabel: Record<LearningRevision['status'], string> = {
  draft: 'Draft', in_review: 'In review', approved: 'Approved', published: 'Published',
};

/** Maps CMS unit errors to actions an Editor or Publisher can take; raw codes stay out of the main copy. */
export function unitErrorMessage(error: unknown): string {
  if (!(error instanceof AuthApiError)) return 'The server did not confirm this action. Check your connection, reload the revision and retry.';
  switch (error.code) {
    case 'RIGHTS_NOT_CONFIRMED': return 'Confirm that you checked source rights and attribution before approving.';
    case 'SELF_APPROVAL_FORBIDDEN': return 'You created this revision. A different Publisher must approve it.';
    case 'PUBLICATION_NOT_CONFIGURED': return 'Publishing learning units is turned off in this environment.';
    case 'UNIT_REVISION_NOT_FOUND': return 'No unit revision has this ID. Check the ID and try again.';
    case 'PAIR_REVISION_NOT_PUBLISHED': return 'Publish the linked vocabulary pair before approving this unit.';
    case 'DEPENDENCY_UNAVAILABLE': return 'The service is temporarily unavailable. Reload the revision to see whether your action was saved.';
  }
  if (error.status === 400) return 'The request was not accepted. Check the revision ID and try again.';
  if (error.status === 401) return 'Sign in again to continue.';
  if (error.status === 403) return 'You do not have permission for this action.';
  if (error.status === 404) return 'No unit revision has this ID. Check the ID and try again.';
  if (error.status === 409) return 'This revision changed since you loaded it. Reload it before trying again.';
  if (error.status >= 500) return 'The service is temporarily unavailable. Reload the revision to see whether your action was saved.';
  return 'The request was not accepted. Reload the revision and try again.';
}

const componentLabel = (key: string, review: LearningReview) => {
  if (key.startsWith('option:')) {
    const index = review.options.findIndex(option => `option:${option.id}` === key);
    return index >= 0 ? `Option ${index + 1}` : 'Option';
  }
  return key.charAt(0).toUpperCase() + key.slice(1);
};

/**
 * CMS review of one Self-introduction unit revision: load by ID, read every learner-facing
 * component with its provenance, then Submit, Approve or Publish. Creating units stays in the
 * import script for now. The server enforces roles and separation of duties.
 */
export function UnitRevisionReview() {
  const [revisionId, setRevisionId] = useState('');
  const [review, setReview] = useState<LearningReview | null>(null);
  const [busy, setBusy] = useState('');
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  const [rightsChecked, setRightsChecked] = useState(false);

  async function load(id = revisionId.trim()) {
    const result = await learningContentApi.review(id);
    setReview(result); setRevisionId(id); setRightsChecked(false);
  }
  async function run(label: string, action: () => Promise<unknown>, success: string) {
    setBusy(label); setNotice(''); setError('');
    try { await action(); setNotice(success); }
    catch (failure) { setError(unitErrorMessage(failure)); }
    finally { setBusy(''); }
  }
  const revision = review?.revision;
  return <section className="workspace-card" aria-labelledby="unit-review-heading">
    <h2 id="unit-review-heading">Learning unit revision</h2>
    <p>Open a unit revision by ID. An Editor submits it; a different Publisher approves and publishes it.</p>
    <form className="workspace-form" onSubmit={event => {
      event.preventDefault();
      void run('Loading revision…', () => load(), 'Revision loaded.');
    }}>
      <label>Unit revision ID <input value={revisionId} onChange={event => setRevisionId(event.target.value)} required /></label>
      <button disabled={Boolean(busy) || !revisionId.trim()}>Load unit revision</button>
    </form>
    <p role="status" aria-live="polite">{busy || notice}</p>
    {error && <p role="alert" className="workspace-error">{error}</p>}
    {!review && !busy && !error && <p>No unit revision loaded yet.</p>}
    {review && revision && <div className="workspace-review">
      <p>Status: <strong>{statusLabel[revision.status]}</strong> · Version: {revision.version}
        {revision.status === 'published' && ' · Learners can see this revision.'}</p>
      <dl className="workspace-unit">
        <dt>Title</dt><dd><MixedLanguageText text={review.titleEn} /></dd>
        <dt>Objective</dt><dd><MixedLanguageText text={review.objectiveEn} /></dd>
        <dt>Prompt</dt><dd><MixedLanguageText text={review.promptEn} /></dd>
        <dt>Explanation (shown after answering)</dt><dd><MixedLanguageText text={review.explanationEn} /></dd>
      </dl>
      <h3>Options</h3>
      <ol>{review.options.map(option => <li key={option.id}>
        <MixedLanguageText text={option.text} />{option.correct && <strong> (correct answer)</strong>}
      </li>)}</ol>
      <h3>Provenance by component</h3>
      <div className="workspace-table-wrap"><table className="workspace-table">
        <thead><tr><th scope="col">Component</th><th scope="col">Author</th><th scope="col">Source</th>
          <th scope="col">Rights basis</th><th scope="col">License</th><th scope="col">Attribution</th></tr></thead>
        <tbody>{review.provenance.map(item => <tr key={item.componentKey}>
          <th scope="row">{componentLabel(item.componentKey, review)}</th><td>{item.authorName}</td>
          <td>{item.sourceKind} · {item.referenceNote}</td><td>{item.rightsBasis}</td>
          <td>{item.licenseCode}</td><td>{item.attribution}</td>
        </tr>)}</tbody>
      </table></div>
      <p>Linked pair revision: <code>{review.pairRevisionId}</code></p>
      <div className="workspace-actions">
        {revision.status === 'draft' && <button disabled={Boolean(busy)} onClick={() => run('Submitting…',
          async () => { await learningContentApi.submit(revision); await load(); }, 'Submitted for review.')}>Submit for review</button>}
        {revision.status === 'in_review' && <>
          <label className="workspace-check"><input type="checkbox" checked={rightsChecked}
            onChange={event => setRightsChecked(event.target.checked)} />I checked source rights and attribution</label>
          <button disabled={Boolean(busy) || !rightsChecked} onClick={() => run('Approving…',
            async () => { await learningContentApi.approve(revision, rightsChecked); await load(); }, 'Approved.')}>Approve</button>
        </>}
        {revision.status === 'approved' && <button disabled={Boolean(busy)} onClick={() => run('Publishing…',
          async () => { await learningContentApi.publish(revision); await load(); }, 'Published.')}>Publish</button>}
        {error && <button type="button" disabled={Boolean(busy)} onClick={() => run('Loading revision…', () => load(),
          'Revision reloaded.')}>Reload revision</button>}
      </div>
    </div>}
  </section>;
}
