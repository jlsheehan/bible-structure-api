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
//        else return String.format(getReferenceTemplate(), reference.getBookName().getAbbreviation(), reference.getChapter(), reference.getVerse());
    }

    @Override
    public String formatChapter(Reference reference) {
        return substituteTemplate(getChapterTemplate(), reference);
//        return String.format("%s. %d", reference.getBookName().getAbbreviation(), reference.getChapter());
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

//    @Override
//    public ReferenceBuilder parse(String citationString) throws ReferenceParseException {
//        final String parserPattern = "(?<book>(?<abbrev>(?<prefix>[1-3][ ])?[A-Z][a-z]{1,5})[\\.])(?<chapVerse>[ ](?<lowRange>(?<startChapter>[1-9][0-9]*)([\\:](?<startVerse>[1-9][0-9]*))?)(?<highRange>(?:[-])(?<endChapter>[1-9][0-9]*)((?:[\\:])(?<endVerse>[1-9][0-9]*))?)?)?";
//
//        ReferenceBuilder builder = new ReferenceBuilder();
//
//        Pattern pattern = Pattern.compile(parserPattern);
//        Matcher matcher = pattern.matcher(citationString);
//        try {
//            if (matcher.find()) {
//                builder.book(BookName.valueOfAbbreviation(matcher.group("abbrev")));
//                if (matcher.group("startChapter") != null)
//                    builder.chapter(Integer.valueOf(matcher.group("startChapter")));
//                if (matcher.group("startVerse") != null)
//                    builder.verse(Integer.valueOf(matcher.group("startVerse")));
////                if (startChapter.isPresent() && startVerse.isPresent()) references.add(new Reference(bookName, startChapter.get(), startVerse.get()));
////                else if (startChapter.isPresent()) references.add(new Reference(bookName, startChapter.get()));
//                if (matcher.group("startChapter") != null && matcher.group("startVerse") != null && matcher.group("endChapter") != null && matcher.group("endVerse") == null) {
//                    // we have caught endVerse in endChapter, to make it simple we will set endChapter to startChapter
//                    builder.endChapter(Integer.valueOf(matcher.group("startChapter")));
//                    builder.endVerse(Integer.valueOf(matcher.group("endChapter")));
//                } else if (matcher.group("endChapter") != null && (matcher.group("endVerse") != null)) {
//                    builder.endChapter(Integer.valueOf(matcher.group("endChapter")));
//                    builder.endVerse(Integer.valueOf(matcher.group("endVerse")));
//                } else if (matcher.group("endChapter") != null)
//                    builder.endChapter(Integer.valueOf(matcher.group("endChapter")));
//                logger.warn("Parsed {} to builder {}", citationString, builder);
//                return builder;
//            } else throw new ReferenceParseException("No citiation found :(");
//        } catch (BookNotFoundException e) {
//            throw new ReferenceParseException(e);
//        }
//    }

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
