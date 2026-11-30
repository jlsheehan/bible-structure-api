package bible;

import bible.exceptions.BookNotFoundException;
import bible.exceptions.ReferenceParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MLAFormatter extends AbstractReferenceFormatter {

    private Logger logger = LoggerFactory.getLogger(MLAFormatter.class);


    @Override
    public ReferenceBuilder parse(String citationString) throws ReferenceParseException {
        final String citationPattern = "(?<book>(?<abbrev>(?<prefix>[1-3][ ])?[A-Z][a-z]{1,5})[\\.])(?<chapVerse>[ ](?<lowRange>(?<startChapter>[1-9][0-9]*)([\\.](?<startVerse>[1-9][0-9]*))?)(?<highRange>(?:[-])(?<endChapter>[1-9][0-9]*)((?:[\\.])(?<endVerse>[1-9][0-9]*))?)?)?";

        ReferenceBuilder builder = new ReferenceBuilder();

        Pattern pattern = Pattern.compile(citationPattern);
        Matcher matcher = pattern.matcher(citationString);
        try {
            if (matcher.find()) {
                builder.book(BookName.valueOfAbbreviation(matcher.group("abbrev")));
                if (matcher.group("startChapter") != null)
                    builder.chapter(Integer.valueOf(matcher.group("startChapter")));
                if (matcher.group("startVerse") != null)
                    builder.verse(Integer.valueOf(matcher.group("startVerse")));
//                if (startChapter.isPresent() && startVerse.isPresent()) references.add(new Reference(bookName, startChapter.get(), startVerse.get()));
//                else if (startChapter.isPresent()) references.add(new Reference(bookName, startChapter.get()));
                if (matcher.group("startChapter") != null && matcher.group("startVerse") != null && matcher.group("endChapter") != null && matcher.group("endVerse") == null) {
                    // we have caught endVerse in endChapter, to make it simple we will set endChapter to startChapter
                    builder.endChapter(Integer.valueOf(matcher.group("startChapter")));
                    builder.endVerse(Integer.valueOf(matcher.group("endChapter")));
                } else if (matcher.group("endChapter") != null && (matcher.group("endVerse") != null)) {
                    builder.endChapter(Integer.valueOf(matcher.group("endChapter")));
                    builder.endVerse(Integer.valueOf(matcher.group("endVerse")));
                } else if (matcher.group("endChapter") != null)
                    builder.endChapter(Integer.valueOf(matcher.group("endChapter")));
                logger.warn("Parsed {} to builder {}", citationString, builder);
                return builder;
            } else throw new ReferenceParseException("No citiation found :(");
        } catch (BookNotFoundException e) {
            throw new ReferenceParseException(e);
        }
    }

    String getReferenceTemplate() {
        return "${abbrev}. ${chapter}.${verse}";
    }

    String getChapterTemplate() {
        return "${abbrev}. ${chapter}";
    }

    String getChaptersTemplate() {
        return "${abbrev}. ${chapter}-${endChapter}";
    }

    String getPassageTemplate() {
        return "${abbrev}. ${chapter}.${verse}-${endChapter}.${endVerse}";
    }

    String getShortPassageTemplate() {
        return "${abbrev}. ${chapter}.${verse}-${endVerse}";
    }

}
