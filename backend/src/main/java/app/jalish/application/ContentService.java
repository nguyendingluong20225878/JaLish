package app.jalish.application;

import java.util.List;
import java.util.UUID;

public interface ContentService {
    Draft create(UUID actor,Create input);
    Draft submit(UUID actor,UUID revision,long version);
    Draft approve(UUID actor,UUID revision,long version,boolean rightsConfirmed);
    Draft publish(UUID actor,UUID revision,long version);
    Review review(UUID actor,UUID revision);
    Pair detail(UUID pair);
    List<Pair> search(String query,UUID cursor,int limit);
    record Create(String englishLemma,String japaneseLemma,String partOfSpeech,String englishDefinition,
                  String japaneseSenseDefinition,String displayEnglish,String displayJapanese,String japaneseReading,
                  String usageNoteEnglish,String contextEnglish,String contextJapanese,String exampleEnglish,
                  String exampleJapanese,String sourceKind,String sourceUrl,String sourceAuthor,String sourceVersion,String licenseCode) {}
    record Draft(UUID pairId,UUID revisionId,String status,long version) {}
    record Pair(UUID pairId,UUID revisionId,String displayEnglish,String displayJapanese,String japaneseReading,
                String definitionEnglish,String usageNoteEnglish,String contextEnglish,String contextJapanese,
                List<Example> examples) {}
    record Example(String english,String japanese,String japaneseReading) {}
    record Review(Draft draft,Pair pair,String sourceKind,String sourceUrl,String sourceAuthor,String sourceVersion,
                  String licenseCode,boolean rightsConfirmed) {}
}
