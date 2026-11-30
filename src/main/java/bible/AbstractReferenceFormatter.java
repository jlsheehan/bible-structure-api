package bible;

import bible.exceptions.*;
import org.apache.commons.text.StringSubstitutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractReferenceFormatter implements ReferenceFormatter {

    private Logger logger = LoggerFactory.getLogger(AbstractReferenceFormatter.class);

    @Override
    public String formatReference(Reference reference) throws ReferenceIncompleteException, ReferenceNotFoundException {
        if (reference.getVerse() == null) throw new ReferenceIncompleteException();
        else return substituteTemplate(getReferenceTemplate(), reference);
    }

    @Override
    public String formatChapter(Reference reference) {
        return substituteTemplate(getChapterTemplate(), reference);
    }

    @Override
    public String formatBook(Reference reference) {
        return String.format("%s.", reference.getBookName().getAbbreviation());
    }

    @Override
    public String formatChapters(Reference reference, Reference endReference) throws BadReferenceException {
        if (reference.getBookName().equals(endReference.getBookName())) return substituteTemplate(getChaptersTemplate(), reference, endReference);
        else throw new BadReferenceException();
    }

    @Override
    public String formatPassage(Reference reference, Reference endReference) throws BadReferenceException {
        if (
                reference.getBookName().equals(endReference.getBookName()) &&
                reference.getChapter().equals(endReference.getChapter()) &&
                reference.getVerse() != null &&
                endReference.getVerse() != null) {
            logger.info("{}", endReference);
            return substituteTemplate(getShortPassageTemplate(), reference, endReference);
        } else if (
                reference.getBookName().equals(endReference.getBookName()) &&
                reference.getVerse() != null &&
                endReference.getVerse() != null) {
            return substituteTemplate(getPassageTemplate(), reference, endReference);
        } else if (
                reference.getBookName().equals(endReference.getBookName()) &&
                reference.getVerse() == null &&
                endReference.getVerse() == null) {
            return substituteTemplate(getChaptersTemplate(), reference, endReference);
        } else throw new BadReferenceException();
    }

    abstract String getReferenceTemplate();

    abstract String getChapterTemplate();

    abstract String getChaptersTemplate();

    abstract String getPassageTemplate();

    abstract String getShortPassageTemplate();

    private String substituteTemplate(String template, Reference reference) {
        StringSubstitutor substitutor = new StringSubstitutor(reference.templateValues());
        return substitutor.replace(template);
    }

    private String substituteTemplate(String template, Reference reference, Reference endReference) {
        StringSubstitutor substitutor = new StringSubstitutor(reference.templateValuesWith(endReference));
        return substitutor.replace(template);
    }

}
