// TypingTutor.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.Timer;

/**
 * Fast Typing Tutor - Swing
 */
public class TypingTutor {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TutorFrame().setVisible(true));
    }
}

class TutorFrame extends JFrame {
    private JLabel wordLabel;
    private JTextField inputField;
    private JLabel timerLabel, scoreLabel, statusLabel;
    private JButton startBtn, resetBtn;
    private String[] words = {
        "apple","coffee","river","sun","java","world","keyboard","monitor","mouse","window",
        "function","variable","object","class","method","thread","process","network","socket","array",
        "matrix","engine","mobile","planet","galaxy","happy","coding","compile","execute","project"
    };
    private Random rnd = new Random();
    private Timer countdownTimer;
    private int timeLeft = 5;     // seconds for current word
    private int baseTime = 5;     // base allowed time, reduces as player scores
    private int score = 0;
    private int highScore = 0;

    public TutorFrame() {
        setTitle("Fast Typing Tutor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridLayout(2,1));
        JPanel info = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        timerLabel = new JLabel("Time: 0");
        scoreLabel = new JLabel("Score: 0");
        statusLabel = new JLabel("Press Start");
        info.add(timerLabel); info.add(scoreLabel); info.add(statusLabel);

        top.add(info);

        wordLabel = new JLabel("Press Start", SwingConstants.CENTER);
        wordLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        top.add(wordLabel);

        add(top, BorderLayout.NORTH);

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 24));
        add(inputField, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout());
        startBtn = new JButton("Start");
        resetBtn = new JButton("Reset");
        bottom.add(startBtn);
        bottom.add(resetBtn);
        add(bottom, BorderLayout.SOUTH);

        // Timer: ticks every 1 second
        countdownTimer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Time: " + timeLeft);
            if (timeLeft <= 0) {
                countdownTimer.stop();
                statusLabel.setText("Time up! Game Over. Score: " + score);
                if (score > highScore) {
                    highScore = score;
                }
                wordLabel.setText("Game Over! High: " + highScore);
                inputField.setEnabled(false);
            }
        });

        startBtn.addActionListener(e -> startGame());
        resetBtn.addActionListener(e -> resetGame());

        // handle enter press to submit typed word
        inputField.addActionListener(e -> checkInput());

        // disable typing initially
        inputField.setEnabled(false);
    }

    private void startGame() {
        score = 0;
        baseTime = 5;   // reset speed
        inputField.setEnabled(true);
        inputField.requestFocus();
        statusLabel.setText("Go!");
        nextWord();
    }

    private void resetGame() {
        countdownTimer.stop();
        score = 0;
        timerLabel.setText("Time: 0");
        scoreLabel.setText("Score: 0");
        wordLabel.setText("Press Start");
        inputField.setText("");
        inputField.setEnabled(false);
        statusLabel.setText("Reset");
    }

    private void nextWord() {
        String w = words[rnd.nextInt(words.length)];
        wordLabel.setText(w);
        inputField.setText("");
        // compute time allowed: baseTime - (score/5) but min 2 seconds
        int allowed = Math.max(2, baseTime - score/5);
        timeLeft = allowed;
        timerLabel.setText("Time: " + timeLeft);
        if (countdownTimer.isRunning()) countdownTimer.stop();
        countdownTimer.start();
    }

    private void checkInput() {
        if (!inputField.isEnabled()) return;
        String typed = inputField.getText().trim();
        String target = wordLabel.getText().trim();
        if (typed.equals(target)) {
            // correct
            score++;
            scoreLabel.setText("Score: " + score);
            statusLabel.setText("Correct!");
            // increase difficulty a bit: after each 3 correct, reduce baseTime by 1 (min 2)
            if (score % 3 == 0 && baseTime > 2) {
                baseTime--;
            }
            // next word
            nextWord();
        } else {
            // wrong
            statusLabel.setText("Wrong! Try next.");
            // small penalty: reduce timeLeft by 1
            timeLeft = Math.max(1, timeLeft - 1);
            timerLabel.setText("Time: " + timeLeft);
        }
    }
}
