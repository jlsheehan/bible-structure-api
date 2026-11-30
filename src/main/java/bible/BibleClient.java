package bible;

import bible.exceptions.ReferenceNotFoundException;

public interface BibleClient {

    Passage getPassage(Reference reference) throws ReferenceNotFoundException;
    Chapter getChapter(Reference reference) throws ReferenceNotFoundException;
    Verse getVerse(Reference reference) throws ReferenceNotFoundException;
}
