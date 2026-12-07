package cs230.group3;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;

import javafx.scene.image.Image;

public final class LevelLoader {
    private static final String ENTITIES_SECTION_LABEL = "ENTITIES:";
    private static final String LAYOUT_SECTION_LABEL = "LAYOUT:";
    private static final String RULES_SECTION_LABEL = "RULES:";

    private static final String ENTITY_GROWS = "GROWS";
    private static final String ENTITY_DOESNT_GROW = "NOGROW";

    private static final String LAYOUT_EMPTY_SPACE = "-";

    private static final String RULE_MOVE_STRING = "MOVE";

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
        Level level = new Level(filePath, name, entities, map, rules);
        entities = null;
        entityShorthands = null;
        map = null;
        rules = null;

        return level;
    }

    private void parseEntities(Scanner levelScanner)
    throws IllegalLevelFormatException, FileNotFoundException {
        entities = new HashMap<>();
        entityShorthands = new HashMap<>();

        String currentLine = "";
        while (levelScanner.hasNextLine()
            && !isSectionLabel(currentLine = levelScanner.nextLine().trim())) {

            // split and validate line
            String[] splitLine = currentLine.split("\\s+");
            if (splitLine.length < 4) {
                throw new IllegalLevelFormatException(
                    "Entity declaration contains less than 4 elements");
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
            if (!splitLine[2].equals(ENTITY_GROWS)
                && !splitLine[2].equals(ENTITY_DOESNT_GROW)) {

                throw new IllegalLevelFormatException(
                    "Entity must specify whether it grows or not");
            }

            boolean grows = splitLine[2].equals(ENTITY_GROWS);

            String[] spritePaths =
                Arrays.copyOfRange(splitLine, 3, splitLine.length);

            // create new entity
            Entity entity = new Entity(
                splitLine[0], loadSpriteList(spritePaths), grows);
            
            entities.put(splitLine[0], entity);
            entityShorthands.put(splitLine[1], entity);
        }

        if (!currentLine.equals(LAYOUT_SECTION_LABEL)) {
            throw new IllegalLevelFormatException(
                "Expected layout section following entities section");
        }
    }

    private static Image[] loadSpriteList(String[] spriteList)
    throws FileNotFoundException {
        Image[] sprites = new Image[spriteList.length];

        for (int i = 0; i < spriteList.length; i++) {
            sprites[i] = new Image(spriteList[i]);
        }

        return sprites;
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
                    throw new IllegalLevelFormatException("Undeclared entity");
                }

                if (!shortHand.equals(LAYOUT_EMPTY_SPACE)) {
                    map.positionEntity(
                        entityShorthands.get(shortHand), new Position(x, y));
                }
            }
        }
    }

    private void parseRules(Scanner levelScanner)
    throws IllegalLevelFormatException {
        if (!levelScanner.hasNextLine()
            || !levelScanner.nextLine().equals(RULES_SECTION_LABEL)) {

            throw new IllegalLevelFormatException(
                "Expected rules section following layout section");
        }

        ArrayList<Rule> rulesList = new ArrayList<>();
        String currentLine = "";
        while (levelScanner.hasNextLine()
            && !isSectionLabel(currentLine = levelScanner.nextLine().trim())) {
            
            try {
                rulesList.add(parseRule(levelScanner, currentLine));
            } catch (NumberFormatException e) {
                throw new IllegalLevelFormatException(e.getMessage());

            } catch (Exception e) {
                throw e;
            }
        }

        rules = rulesList.toArray(new Rule[rulesList.size()]);
    }

    private Rule parseRule(Scanner levelScanner, String ruleString)
    throws IllegalLevelFormatException {
        // check if win condition
        boolean winCondition = false;
        if (ruleString.charAt(0) == '$') {
            winCondition = true;
            ruleString = ruleString.substring(1);
        }

        // break into sections
        String[] ruleSections = ruleString.split(":");
        if (ruleSections.length != 3) {
            throw new IllegalLevelFormatException(
                "Rules must be broken into 3 \":\" seperated sections");
        }

        // clean up sections
        String triggerEntity = ruleSections[0].trim();
        String[] strRequirements = ruleSections[1].trim().split("\\s+");
        String[] strResults = ruleSections[2].trim().split("\\s+");

        // validate requirements/results section
        if (strRequirements.length % 3 != 0) {
            throw new IllegalLevelFormatException(
                "Malformed rule requirements section");
        }
        if (strResults.length % 3 != 0) {
            throw new IllegalLevelFormatException(
                "Malformed rule results section");
        }

        // parse requirements
        RuleRequirement[] requirements =
            new RuleRequirement[strRequirements.length / 3];
        
        for (int i = 0; i < requirements.length; i++) {
            requirements[i] = new RuleRequirement(
                strRequirements[i * 3],
                Integer.parseInt(strRequirements[i * 3 + 2]),
                stringToRequirementType(strRequirements[i * 3 + 1]));
        }

        // parse results
        RuleResult[] results = new RuleResult[strResults.length / 3];
        for (int i = 0; i < results.length; i++) {
            if (strResults[i * 3].equals(RULE_MOVE_STRING)) {
                results[i] = new RuleResult(strResults[i * 3 + 1],
                    strResults[i * 3 + 2]);

            } else {
                results[i] = new RuleResult(strResults[i * 3],
                    Integer.parseInt(strResults[i * 3 + 2]),
                    stringToResultType(strResults[i * 3 + 1]));
            }
        }
        
        return new Rule(triggerEntity, requirements, results, winCondition);
    }

    private static RuleRequirement.RRType stringToRequirementType(String s)
    throws IllegalLevelFormatException {
        switch (s) {
            case "=":
                return RuleRequirement.RRType.ENTITY_EQUAL_TO_LEVEL;

            case "<":
                return RuleRequirement.RRType.ENTITY_LESS_THAN_LEVEL;

            case ">":
                return RuleRequirement.RRType.ENTITY_GREATER_THAN_LEVEL;
        
            default:
                throw new IllegalLevelFormatException(
                    "Invalid rule requirement type");
        }
    }

    private static RuleResult.RRType stringToResultType(String s)
    throws IllegalLevelFormatException {
        switch (s) {
            case "=":
                return RuleResult.RRType.SET_LEVEL;

            case "+":
                return RuleResult.RRType.ADD_LEVEL;

            case "-":
                return RuleResult.RRType.SUB_LEVEL;
        
            default:
                throw new IllegalLevelFormatException(
                    "Invalid rule result type");
        }
    }

    private static boolean isSectionLabel(String s) {
        return s.equals(ENTITIES_SECTION_LABEL)
            || s.equals(LAYOUT_SECTION_LABEL)
            || s.equals(RULES_SECTION_LABEL);
    }
}
