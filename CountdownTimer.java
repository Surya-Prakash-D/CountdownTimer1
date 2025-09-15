import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CountdownTimer extends JFrame {
    private JLabel timeLabel;
    private JTextField secondsField;
    private Timer countdownTimer;
    private Timer animationTimer;
    private int remainingTime;
    private int animationSize = 10;
    private boolean isGrowing = true;
    private Color[] animationColors = {Color.RED, Color.ORANGE, Color.YELLOW};
    private int colorIndex = 0;
    private int colorChangeCounter = 0;

    public CountdownTimer() {
        setTitle("Countdown Timer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLayout(new BorderLayout());
        
        // Input panel
        JPanel inputPanel = new JPanel();
        secondsField = new JTextField(5);
        JButton startButton = new JButton("Start Countdown");
        
        inputPanel.add(new JLabel("Enter seconds:"));
        inputPanel.add(secondsField);
        inputPanel.add(startButton);
        
        // Time display panel
        JPanel timePanel = new JPanel();
        timePanel.setLayout(new BorderLayout());
        
        timeLabel = new JLabel("00", SwingConstants.CENTER);
        timeLabel.setFont(new Font("Arial", Font.BOLD, 72));
        timeLabel.setForeground(Color.BLUE);
        
        timePanel.add(timeLabel, BorderLayout.CENTER);
        
        // Add components to frame
        add(inputPanel, BorderLayout.NORTH);
        add(timePanel, BorderLayout.CENTER);
        
        // Button action
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int seconds = Integer.parseInt(secondsField.getText());
                    if (seconds <= 0) throw new NumberFormatException();
                    
                    startCountdown(seconds);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CountdownTimer.this, 
                            "Please enter a valid positive number", 
                            "Input Error", 
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        setVisible(true);
    }
    
    private void startCountdown(int seconds) {
        // Stop existing timers if running
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        
        // Reset animation state
        animationSize = 10;
        isGrowing = true;
        colorIndex = 0;
        colorChangeCounter = 0;
        
        remainingTime = seconds;
        updateTimeDisplay();
        
        countdownTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                remainingTime--;
                if (remainingTime <= 0) {
                    countdownTimer.stop();
                    timeLabel.setText("0");
                    startAnimation();
                } else {
                    updateTimeDisplay();
                }
            }
        });
        countdownTimer.start();
    }
    
    private void updateTimeDisplay() {
        timeLabel.setText(String.valueOf(remainingTime));
    }
    
    private void startAnimation() {
        // Create a custom panel for the animation
        JPanel animationPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Draw "TIME'S UP!" text with animation effects
                String text = "TIME'S UP!";
                Font font = new Font("Arial", Font.BOLD, animationSize);
                g.setFont(font);
                
                // Center the text
                FontMetrics fm = g.getFontMetrics();
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getHeight();
                
                // Set color with cycling effect
                g.setColor(animationColors[colorIndex]);
                
                // Draw the text
                g.drawString(text, getWidth()/2 - textWidth/2, getHeight()/2 + textHeight/4);
                
                // Add some visual effects
                g.setColor(new Color(255, 255, 255, 100));
                g.drawString(text, getWidth()/2 - textWidth/2 + 5, getHeight()/2 + textHeight/4 + 5);
            }
        };
        
        animationPanel.setBackground(Color.BLACK);
        
        // Replace the time panel with animation panel
        getContentPane().remove(1); // Remove the center component (time panel)
        add(animationPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
        
        // Animation timer for growing/shrinking text and color change
        animationTimer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isGrowing) {
                    animationSize += 2;
                    if (animationSize >= 100) {
                        isGrowing = false;
                    }
                } else {
                    animationSize -= 2;
                    if (animationSize <= 40) {
                        isGrowing = true;
                    }
                }
                
                // Change color periodically
                colorChangeCounter++;
                if (colorChangeCounter >= 10) {
                    colorIndex = (colorIndex + 1) % animationColors.length;
                    colorChangeCounter = 0;
                }
                
                animationPanel.repaint();
            }
        });
        animationTimer.start();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CountdownTimer();
            }
        });
    }
}