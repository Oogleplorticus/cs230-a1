package cs230.group3;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Scanner;

public final class LevelLoader {
    private static final String ENTITIES_SECTION_LABEL = "ENTITIES:";
    private static final String LAYOUT_SECTION_LABEL = "LAYOUT:";
    private static final String RULES_SECTION_LABEL = "RULES:";

    private static final String LAYOUT_EMPTY_SPACE = "-";

    private HashMap<String, Entity> entities;
    private HashMap<String, Entity> entityShorthands;
    private LevelMap map;
    private Rule[] rules;

    public LevelLoader() {
        entities = null;
        entityShorthands = null;
        map = null;
        rules = null;
    }

    public Level loadLevel(String filePath)
    throws FileNotFoundException, IllegalLevelFormatException {
        // open file
        File levelFile = new File(filePath);
        Scanner levelScanner = new Scanner(levelFile);

        // parse file
        String name = levelScanner.nextLine().trim();
        parseEntities(levelScanner);
        parseLayout(levelScanner);
        parseRules(levelScanner);

        levelScanner.close();

        // create level object and clean up own state
        Level level = new Level(name, entities, map, rules);
        entities = null;
        entityShorthands = null;
        map = null;
        rules = null;

        return level;
    }

    private void parseEntities(Scanner levelScanner)
    throws IllegalLevelFormatException {
        entities = new HashMap<>();
        entityShorthands = new HashMap<>();

        String currentLine = "";
        while (levelScanner.hasNextLine()
            && !isSectionLabel(currentLine = levelScanner.nextLine().trim())) {
            
            // split and validate line
            String[] splitLine = currentLine.split("\\s+");
            if (splitLine.length < 2) {
                throw new IllegalLevelFormatException(
                    "Entity declaration contains less than two elements");
            }
            if (entities.containsKey(splitLine[0])) {
                throw new IllegalLevelFormatException(
                    "Attempted declaration of prexisting entity");
            }
            if (entityShorthands.containsKey(splitLine[1])) {
                throw new IllegalLevelFormatException(
                    "Attempted declaration of prexisting entity shorthand");
            }
            if (splitLine[1].equals(LAYOUT_EMPTY_SPACE)) {
                throw new IllegalLevelFormatException(
                    "Attempted shorthand declaration of empty space value");
            }

            // create new entity
            Entity entity = new Entity(splitLine[0]);
            entities.put(splitLine[0], entity);
            entityShorthands.put(splitLine[1], entity);
        }

        if (!currentLine.equals(LAYOUT_SECTION_LABEL)) {
            throw new IllegalLevelFormatException(
                "Expected layout section following entities section");
        }
    }

    private void parseLayout(Scanner levelScanner)
    throws IllegalLevelFormatException {
        // get width and height
        if (!levelScanner.hasNextInt()) {
            throw new IllegalLevelFormatException(
                "Expected map width when parsing layout");
        }
        int width = levelScanner.nextInt();
        if (!levelScanner.hasNextInt()) {
            throw new IllegalLevelFormatException(
                "Expected map height when parsing layout");
        }
        int height = levelScanner.nextInt();
        levelScanner.nextLine();

        // parse layout
        map = new LevelMap(width, height);

        for (int y = 0; y < height; y++) {
            // get and validate row
            if (!levelScanner.hasNextLine()) {
                throw new IllegalLevelFormatException(
                    "Expected row for layout");
            }
            String[] row = levelScanner.nextLine().split("\\s+");
            if (row.length != width) {
                throw new IllegalLevelFormatException(
                    "Invalid width for layout row");
            }
            
            // parse columns
            for (int x = 0; x < height; x++) {
                String shortHand = row[x];

                if (!entityShorthands.containsKey(shortHand)
                    && !shortHand.equals(LAYOUT_EMPTY_SPACE)) {
                    throw new IllegalLevelFormatException(
                        "Undeclared entity shorthand in layout");
                }

                if (!shortHand.equals(LAYOUT_EMPTY_SPACE)) {
                    map.positionEntity(entityShorthands.get(shortHand), x, y);
                }
            }
        }
    }

    private void parseRules(Scanner levelScanner)
    throws IllegalLevelFormatException {
        // TODO implementation
        rules = new Rule[0];
    }

    private static boolean isSectionLabel(String s) {
        return s.equals(ENTITIES_SECTION_LABEL)
            || s.equals(LAYOUT_SECTION_LABEL)
            || s.equals(RULES_SECTION_LABEL);
    }
}
