import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CampusNavigatorNetwork implements Serializable {
    static final long serialVersionUID = 11L;
    public double averageCartSpeed;
    public final double averageWalkingSpeed = 1000 / 6.0;
    public int numCartLines;
    public Station startPoint;
    public Station destinationPoint;
    public List<CartLine> lines;

    /**
     * Write the necessary Regular Expression to extract string constants from the fileContent
     * @return the result as String
     */
    public String getStringVar(String varName, String fileContent) {
        Pattern p = Pattern.compile("[\\t ]*" + varName + "\\s*=\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(fileContent);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    /**
     * Write the necessary Regular Expression to extract floating point numbers from the fileContent
     * Your regular expression should support floating point numbers with an arbitrary number of
     * decimals or without any (e.g. 5, 5.2, 5.02, 5.0002, etc.).
     * @return the result as Double
     */
    public Double getDoubleVar(String varName, String fileContent) {
        Pattern p = Pattern.compile("[\\t ]*" + varName + "\\s*=\\s*([0-9]+(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(fileContent);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return 0.0;
    }

    public int getIntVar(String varName, String fileContent) {
        Pattern p = Pattern.compile("[\\t ]*" + varName + "[\\t ]*=[\\t ]*([0-9]+)");
        Matcher m = p.matcher(fileContent);
        m.find();
        return Integer.parseInt(m.group(1));
    }

    /**
     * Write the necessary Regular Expression to extract a Point object from the fileContent
     * points are given as an x and y coordinate pair surrounded by parentheses and separated by a comma
     * @return the result as a Point object
     */
    public Point getPointVar(String varName, String fileContent) {
        Pattern p = Pattern.compile("[\\t ]*" + varName + "\\s*=\\s*\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)");
        Matcher m = p.matcher(fileContent);
        if (m.find()) {
            return new Point(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
        }
        return new Point(0, 0);
    }

    /**
     * Function to extract the cart lines from the fileContent by reading train line names and their
     * respective stations.
     * @return List of CartLine instances
     */
    public List<CartLine> getCartLines(String fileContent) {
        List<CartLine> cartLines = new ArrayList<>();

        Pattern blockPattern = Pattern.compile("cart_line_name\\s*=\\s*\"[^\"]+\"\\s*cart_line_stations\\s*=\\s*((\\(\\s*\\d+\\s*,\\s*\\d+\\s*\\)\\s*)+)", Pattern.MULTILINE);
        Matcher blockMatcher = blockPattern.matcher(fileContent);

        int cartIndex = 0;
        while (blockMatcher.find()) {
            String block = blockMatcher.group(0); // full cart block
            String stationsText = blockMatcher.group(1); // group with stations only

            String cartName = getStringVar("cart_line_name", block);
            if (cartName == null) cartName = "CartLine" + (++cartIndex);

            List<Station> stations = new ArrayList<>();
            Matcher stationMatcher = Pattern.compile("\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)").matcher(stationsText);
            int index = 1;
            while (stationMatcher.find()) {
                int x = Integer.parseInt(stationMatcher.group(1));
                int y = Integer.parseInt(stationMatcher.group(2));
                String desc = cartName + " Station " + index++;
                stations.add(new Station(new Point(x, y), desc));
            }

            cartLines.add(new CartLine(cartName, stations));
        }

        return cartLines;
    }

    /**
     * Function to populate the given instance variables of this class by calling the functions above.
     */
    public void readInput(String filename) {
        try {
            String fileContent = new String(Files.readAllBytes(Paths.get(filename)));

            this.numCartLines = getIntVar("num_cart_lines", fileContent);
            this.averageCartSpeed = getDoubleVar("average_cart_speed", fileContent);
            this.startPoint = new Station(getPointVar("starting_point", fileContent), "Starting Point");
            this.destinationPoint = new Station(getPointVar("destination_point", fileContent), "Final Destination");
            this.lines = getCartLines(fileContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
