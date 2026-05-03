package uk.ac.soton.comp1206.component;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Transition;
import javafx.beans.property.*;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * ScoresList extends VBox, creates a list of scores and displays them. It also reads and writes the scores file
 */
public class ScoresList extends VBox {

    /**
     * A list of scores
     */
    public final SimpleListProperty<Pair<String, Integer>> scores = new SimpleListProperty<>();

    /**
     * The user's name
     */
    private StringProperty name = new SimpleStringProperty();

    private static final Logger logger = LogManager.getLogger(ScoresList.class);

    /**
     * An Arraylist of the scores
     */
    private ArrayList<HBox> scoreList = new ArrayList<>();

    /**
     * create a new ScoresList in the centre of the window
     */
    public ScoresList() {
        this.getStyleClass().add("scores");
        this.setAlignment(Pos.CENTER);
        this.setSpacing(3.0);
    }

    /**
     * Reads the scores from scores.txt
     * @return an ArrayList of all the scores in scores.txt
     */
    public static ArrayList<Pair<String, Integer>> readscores() {
        logger.info("Loading scores from scores.txt");
        ArrayList<Pair<String, Integer>> output = new ArrayList<>();

        try {
            Path path = Paths.get("scores.txt");
            if (Files.notExists(path)) {
                logger.info("filling scores");
                ArrayList<Pair<String, Integer>> fillerScores = new ArrayList<>();
                for(int i = 0; i < 10; ++i) {
                    fillerScores.add(new Pair<>("Sam", 100 * (10 - i)));
                }
                writeScores(fillerScores);
            }

            List<String> scores = Files.readAllLines(path);
            logger.info("Reading scores");
            for (String score : scores) {
                logger.info("Score: {}", score);
                String[] components = score.split(":");
                output.add(new Pair<>(components[0], Integer.parseInt(components[1])));
            }
        } catch (Exception e) {
            logger.error("Scores.txt cannot be read: " + e.getMessage());
            e.printStackTrace();
        }

        return output;
    }

    /**
     * Writes a list of scores to scores.txt
     * @param scores the list of scores
     */
    public static void writeScores(List<Pair<String, Integer>> scores) {
        logger.info("Writing scores");
        scores.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        try {
            Path path = Paths.get("scores.txt");
            StringBuilder result = new StringBuilder();
            int counter = 0;
            for (Pair<String, Integer> stringIntegerPair : scores) {
                counter++;
                String score = (String) ((Pair<?, ?>) stringIntegerPair).getKey();
                result.append(score).append(":").append(((Pair<?, ?>) stringIntegerPair).getValue()).append("\n");
                if (counter >= 10) {
                    break;
                }
            }
            Files.writeString(path, result.toString());
        } catch (Exception e) {
            logger.error("scores.txt cannot be written to: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * adds the new scores to scoresList
     */
    public void updateList() {
        logger.info("updating scores list");
        for (Pair<String, Integer> score: this.scores) {
            HBox scoreList = new HBox();
            scoreList.setOpacity(0.0);
            scoreList.getStyleClass().add("scoreitem");
            scoreList.setAlignment(Pos.CENTER);
            scoreList.setSpacing(9.0);
            Text username = new Text(score.getKey() + "        ");
            username.getStyleClass().add("Player");
            username.setTextAlignment(TextAlignment.CENTER);
            username.setFill(Color.color(0.933, 0.988, 0.902, 1));
            HBox.setHgrow(username, Priority.ALWAYS);
            Text points = new Text("                  " + score.getValue().toString());
            points.getStyleClass().add("points");
            points.setTextAlignment(TextAlignment.CENTER);
            points.setFill(Color.color(0.933, 0.988, 0.902, 1));
            HBox.setHgrow(points, Priority.ALWAYS);
            scoreList.getChildren().addAll(username, points);
            this.getChildren().add(scoreList);
            this.scoreList.add(scoreList);
        }
    }

    /**
     * Displays the list of scores in a fade animation
     */
    public void show() {
        ArrayList<Transition> transitions = new ArrayList<>();
        for (HBox scoreList : this.scoreList) {
            FadeTransition fade = new FadeTransition(new Duration(200), scoreList);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            transitions.add(fade);
        }
        SequentialTransition transition = new SequentialTransition(transitions.toArray(Animation[]::new));
        transition.play();
    }

    /**
     * Gets the scores
     * @return A list of scores
     */
    public ListProperty<Pair<String, Integer>> score() {
        return this.scores;
    }

    /**
     * gets the user's name
     * @return name
     */
    public StringProperty name() {
        return this.name;
    }
}
