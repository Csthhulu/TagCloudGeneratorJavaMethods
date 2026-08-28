import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * A program that generates a tag cloud from a text file.
 *
 * @author Sumith Pinreddy & Michael Ta
 */
public final class TagCloudGenerator {

    /**
     * No argument constructor--private to prevent instantiation.
     */
    private TagCloudGenerator() {
        // no code needed here
    }

    /**
     * Compares pairs alphabetically by key. conversion done
     */
    private static final class Sort1 implements Comparator<Map.Entry<String, Integer>> {

        @Override
        public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {

            return o1.getKey().toLowerCase().compareTo(o2.getKey());
        }

    }

    /**
     * Compares pairs by decreasing value (count). conversion done
     */
    private static final class Sort2 implements Comparator<Map.Entry<String, Integer>> {

        @Override
        public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {

            int result = o2.getValue().compareTo(o1.getValue());

            if (result == 0) {
                result = o1.getKey().compareTo(o2.getKey());
            }

            return result;

        }

    }

    /**
     * Reads the input file and updates the map with word counts.
     *
     * @param inputFile
     *            name of the input text file
     * @param wordMap
     *            map storing words as keys and counts as values
     */

    public static void fileReader(String inputFile, Map<String, Integer> wordMap) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(inputFile));

            String line = reader.readLine();
            while (line != null) {
                tokenGenerator(line.toLowerCase(), wordMap);
                line = reader.readLine();
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Splits a line of text into words and updates their counts in the map.
     *
     * @param text
     *            line of text to tokenize
     * @param wordMap
     *            map storing words and their counts
     */
    public static void tokenGenerator(String text, Map<String, Integer> wordMap) {
        String[] tokens = text.split("[\\s,\\.\\-:;/\"!?_@#$%&*\\[\\]()+=\\{\\}]+");

        for (String word : tokens) {
            if (!word.equals("")) {
                wordMap.put(word, wordMap.getOrDefault(word, 0) + 1);
            }
        }
    }

    /**
     * Returns a list of map entries sorted by decreasing word count.
     *
     * @param wordMap
     *            map containing words and their counts
     * @return list of entries sorted by count (largest first)
     */
    public static List<Map.Entry<String, Integer>> sortByCount(
            Map<String, Integer> wordMap) {

        List<Map.Entry<String, Integer>> list = new ArrayList<>(wordMap.entrySet());

        Collections.sort(list, new Sort2());

        return list;
    }

    /**
     * Sorts a list of entries alphabetically by word.
     *
     * @param list
     *            list of map entries to sort
     */
    public static void sortAlphabetically(List<Map.Entry<String, Integer>> list) {
        Collections.sort(list, new Sort1());
    }

    /**
     * Returns the CSS font size class number based on count range.
     *
     * @param count
     *            word count
     * @param min
     *            minimum count in selected words
     * @param max
     *            maximum count in selected words
     * @return font size number from 11 to 48
     */
    private static int getFontSize(int count, int min, int max) {
        final int minFont = 11;
        final int maxFont = 48;

        if (max == min) {
            return (minFont + maxFont) / 2;
        }

        return minFont + (count - min) * (maxFont - minFont) / (max - min);
    }

    /**
     * Generates the HTML file displaying the tag cloud.
     *
     * @param outputFile
     *            name of the output HTML file
     * @param inputFile
     *            name of the input file (for display in title)
     * @param topWords
     *            list of top words sorted alphabetically
     * @param numWords
     *            number of words displayed in the tag cloud
     */
    private static void tagCloudPage(String outputFile, String inputFile,
            List<Map.Entry<String, Integer>> topWords, int numWords) {

        try {
            PrintWriter outFile = new PrintWriter(
                    new BufferedWriter(new FileWriter(outputFile)));

            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;

            for (Map.Entry<String, Integer> p : topWords) {
                if (p.getValue() < min) {
                    min = p.getValue();
                }
                if (p.getValue() > max) {
                    max = p.getValue();
                }
            }

            outFile.println("<html>");
            outFile.println("<head>");
            outFile.println(
                    "<title>Top " + numWords + " words in " + inputFile + "</title>");
            outFile.println(
                    "<link href=\"https://cse22x1.engineering.osu.edu/2231/web-sw2/assignments/projects/tag-cloud-generator/data/tagcloud.css\" rel=\"stylesheet\" type=\"text/css\">");
            outFile.println(
                    "<link href=\"tagcloud.css\" rel=\"stylesheet\" type=\"text/css\">");
            outFile.println("</head>");
            outFile.println("<body>");
            outFile.println("<h2>Top " + numWords + " words in " + inputFile + "</h2>");
            outFile.println("<hr>");
            outFile.println("<div class=\"cbox\">");
            outFile.println("<p class=\"cdiv\">");

            for (Map.Entry<String, Integer> p : topWords) {
                int fontSize = getFontSize(p.getValue(), min, max);
                outFile.println("<span style=\"cursor:default\" class=\"f" + fontSize
                        + "\" title=\"count: " + p.getValue() + "\">" + p.getKey()
                        + "</span>");
            }

            outFile.println("</p>");
            outFile.println("</div>");
            outFile.println("</body>");
            outFile.println("</html>");

            outFile.close();

        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }

    /**
     * Returns a list containing the top numWords entries from a sorted list.
     *
     * @param list
     *            list of entries sorted by decreasing count
     * @param numWords
     *            number of top entries to include
     * @return list containing the top numWords entries
     */
    private static List<Map.Entry<String, Integer>> topWordsList(
            List<Map.Entry<String, Integer>> list, int numWords) {

        if (numWords > list.size()) {
            numWords = list.size();
        }

        return new ArrayList<>(list.subList(0, numWords));
    }

    /**
     * Main method.
     *
     * @param args
     *            the command line arguments; unused here
     */
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        // map to store all unsorted terms
        Map<String, Integer> storeMap = new HashMap<>();

        System.out.print("Enter the input file: ");
        String input = in.nextLine();
        System.out.print("Enter the output file: ");
        String output = in.nextLine();
        System.out.print("Enter the positive number of words you want included: ");
        int numWords = in.nextInt();
        while (numWords <= 0) {
            System.out.println();
            System.out.print("Enter a positive integer: ");
            numWords = in.nextInt();
        }
        // reads the file and tokenizes everything into the map
        fileReader(input, storeMap);
        // sorts all terms by decreasing count
        List<Map.Entry<String, Integer>> sortedTerms = sortByCount(storeMap);
        // selects the top numWords entries
        List<Map.Entry<String, Integer>> topWords = topWordsList(sortedTerms, numWords);
        // sorts the selected words alphabetically for display
        sortAlphabetically(topWords);
        // generates the HTML tag cloud page
        tagCloudPage(output, input, topWords, numWords);

        in.close();
    }
}
