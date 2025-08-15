package projectCG;

import javax.swing.*;
import javax.swing.Timer;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class sideView extends JPanel implements ActionListener {
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 600;
    static JFrame frame = new JFrame("Lofi Vending Machine Rain Animation");

    private Timer animationTimer;
    private List<VendingMachine> vendingMachines;
    private List<Cloud> clouds;
    private List<RainDrop> rainDrops;
    private Random random;
    private float time = 0;
    private int spawnCooldown = 0;

    // Lofi color palette
    private final Color SKY_COLOR = new Color(176, 196, 222, 200);
    private final Color GROUND_COLOR = new Color(101, 134, 118);
    private final Color VENDING_BASE = new Color(218, 165, 152);
    private final Color VENDING_ACCENT = new Color(244, 208, 186);
    private final Color SHADOW_COLOR = new Color(0, 0, 0, 30);
    private final Color CLOUD_COLOR = new Color(255, 255, 255, 120);
    private final Color RAIN_COLOR = new Color(173, 216, 230, 80);

    public sideView() {
        this.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        this.setBackground(GROUND_COLOR);

        // Initialize objects
        vendingMachines = new ArrayList<>();
        clouds = new ArrayList<>();
        rainDrops = new ArrayList<>();
        random = new Random();

        // Create initial cloud layer
        for (int i = 0; i < 12; i++) {
            clouds.add(new Cloud(random.nextInt(WINDOW_WIDTH),
                    random.nextInt(120) + 30,
                    40 + random.nextFloat() * 60));
        }

        // Create gentle rain drops
        for (int i = 0; i < 80; i++) {
            rainDrops.add(new RainDrop(
                    random.nextFloat() * WINDOW_WIDTH,
                    random.nextFloat() * WINDOW_HEIGHT,
                    1 + random.nextFloat() * 2));
        }

        // Start animation loop
        animationTimer = new Timer(16, this); // ~60 FPS
        animationTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for smooth graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Draw animated gradient sky
        drawLofiSky(g2d);

        // Draw rain
        for (RainDrop rain : rainDrops) {
            rain.draw(g2d);
        }

        // Draw clouds (background layer)
        for (Cloud cloud : clouds) {
            if (!cloud.dispersing) {
                cloud.draw(g2d);
            }
        }

        // Draw subtle ground pattern
        drawGround(g2d);

        // Draw vending machine shadows first (on ground)
        for (VendingMachine vm : vendingMachines) {
            vm.drawShadow(g2d);
        }

        // Draw vending machines
        for (VendingMachine vm : vendingMachines) {
            vm.draw(g2d);
        }

        // Draw dispersing clouds (foreground layer)
        for (Cloud cloud : clouds) {
            if (cloud.dispersing) {
                cloud.draw(g2d);
            }
        }

        // Draw floating particles for atmosphere
        drawParticles(g2d);

        // Draw title
        transitionToVendingMachine();
    }

    private void drawLofiSky(Graphics2D g2d) {
        // Create animated gradient sky
        float offset = (float) Math.sin(time * 0.008) * 30;

        GradientPaint skyGradient = new GradientPaint(
                0, 0, new Color(176, 196, 222, 200),
                0, WINDOW_HEIGHT / 2 + offset, new Color(244, 208, 186, 120));

        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
    }

    private void drawGround(Graphics2D g2d) {
        g2d.setColor(GROUND_COLOR);
        g2d.fillRect(0, WINDOW_HEIGHT - 120, WINDOW_WIDTH, 120);

        // Add subtle texture lines
        g2d.setColor(new Color(85, 118, 102));
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int i = 0; i < WINDOW_WIDTH; i += 60) {
            int y = WINDOW_HEIGHT - 120 + (int) (Math.sin(i * 0.05 + time * 0.02) * 4);
            g2d.drawLine(i, y, i + 30, y);
        }

        // Add small grass details
        g2d.setColor(new Color(118, 151, 135));
        for (int i = 0; i < WINDOW_WIDTH; i += 40) {
            int x = i + (int) (Math.sin(time * 0.01 + i) * 3);
            int y = WINDOW_HEIGHT - 120 + (int) (Math.sin(i * 0.1) * 2);
            g2d.drawLine(x, y, x, y - 5);
            g2d.drawLine(x + 5, y, x + 5, y - 3);
        }
    }

    private void drawParticles(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 255, 60));
        for (int i = 0; i < 20; i++) {
            float x = (float) ((Math.sin(time * 0.01 + i) * 300 + WINDOW_WIDTH / 2) % WINDOW_WIDTH);
            float y = (float) ((Math.cos(time * 0.015 + i * 0.7) * 200 + WINDOW_HEIGHT / 2) % WINDOW_HEIGHT);
            float size = 1.5f + (float) Math.sin(time * 0.02 + i) * 1f;

            g2d.fill(new Ellipse2D.Float(x, y, size, size));
        }
    }

    private void drawTitle(Graphics2D g2d) {
        // Draw title with lofi styling
        g2d.setColor(new Color(245, 245, 245, 180));
        g2d.fillRoundRect(WINDOW_WIDTH - 280, 30, 250, 80, 20, 20);

        g2d.setColor(new Color(101, 134, 118));
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("Lofi Vending Rain", WINDOW_WIDTH - 270, 60);

        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.drawString("~ peaceful automation ~", WINDOW_WIDTH - 265, 85);
    }

    private void transitionToVendingMachine() {
        // Launch vending machine scene
        try {
            frame.setContentPane(new LofiTaoBinVendingMachine());
            // Placeholder for transition - uncomment when LofiTaoBinVendingMachine is
            // available
        } catch (Exception e) {
            System.out.println("Transition scene not available yet");
        }
        frame.setVisible(true);
        frame.setResizable(false);
    }

    private void spawnVendingMachine() {
        if (spawnCooldown <= 0) {
            int x = 200 + random.nextInt(WINDOW_WIDTH - 400); // ไม่ให้ออกขอบ
            vendingMachines.add(new VendingMachine(x, -100));

            // Create dispersing cloud at spawn location
            clouds.add(new Cloud(x + random.nextInt(100) - 50, 60 + random.nextInt(40), 60, true));

            spawnCooldown = 1000 + random.nextInt(300); // 6-12 วินาที
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        time++;
        spawnCooldown--;

        // Update rain
        for (RainDrop rain : rainDrops) {
            rain.update();
        }

        // Update clouds
        Iterator<Cloud> cloudIterator = clouds.iterator();
        while (cloudIterator.hasNext()) {
            Cloud cloud = cloudIterator.next();
            cloud.update();
            if (cloud.shouldRemove()) {
                cloudIterator.remove();
            }
        }

        // Update vending machines
        Iterator<VendingMachine> vmIterator = vendingMachines.iterator();
        while (vmIterator.hasNext()) {
            VendingMachine vm = vmIterator.next();
            vm.update();

            // Remove machines that have been on ground too long
            if (vm.timeOnGround > 60) { // 10 วินาที
                vmIterator.remove();
            }
        }

        // Spawn new vending machine
        spawnVendingMachine();

        // Add new background clouds occasionally
        if (random.nextInt(400) == 0) {
            clouds.add(new Cloud(random.nextInt(WINDOW_WIDTH),
                    random.nextInt(100) + 40,
                    40 + random.nextFloat() * 50));
        }

        repaint();
    }

    // Rain drop class
    class RainDrop {
        float x, y, speed;
        float length;
        float opacity;

        public RainDrop(float x, float y, float speed) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.length = 10 + random.nextFloat() * 15;
            this.opacity = 30 + random.nextFloat() * 50;
        }

        public void update() {
            y += speed;
            x += Math.sin(time * 0.01 + x * 0.01) * 0.3; // slight wind effect

            if (y > WINDOW_HEIGHT) {
                y = -length;
                x = random.nextFloat() * WINDOW_WIDTH;
            }
        }

        public void draw(Graphics2D g2d) {
            g2d.setColor(new Color(173, 216, 230, (int) opacity));
            g2d.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine((int) x, (int) y, (int) x, (int) (y + length));
        }
    }

    // Cloud class
    class Cloud {
        float x, y, size;
        float opacity = 120;
        boolean dispersing = false;
        float disperseSpeed = 0;
        float driftX = 0;
        float driftY = 0;
        float age = 0;

        public Cloud(float x, float y, float size) {
            this(x, y, size, false);
        }

        public Cloud(float x, float y, float size, boolean dispersing) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.dispersing = dispersing;
            this.driftX = (random.nextFloat() - 0.5f) * 0.3f;
            this.driftY = random.nextFloat() * 0.1f;
            if (dispersing) {
                this.disperseSpeed = 1.5f + random.nextFloat() * 1.5f;
                this.opacity = 180;
            }
        }

        public void update() {
            age++;

            if (!dispersing) {
                // Slow drift for background clouds
                x += driftX;
                y += driftY;

                // Wrap around screen
                if (x < -size)
                    x = WINDOW_WIDTH + size;
                if (x > WINDOW_WIDTH + size)
                    x = -size;
                if (y > WINDOW_HEIGHT)
                    y = -size;
            } else {
                // Dispersing clouds expand and fade
                size += disperseSpeed;
                opacity -= 2.5f;
                disperseSpeed *= 0.985f;

                // Slight upward drift
                y -= 0.5f;
            }
        }

        public boolean shouldRemove() {
            return dispersing && opacity <= 0;
        }

        public void draw(Graphics2D g2d) {
            if (opacity <= 0)
                return;

            Color cloudColor = new Color(255, 255, 255, (int) Math.max(0, opacity));
            g2d.setColor(cloudColor);

            // Main cloud body
            g2d.fill(new Ellipse2D.Float(x - size / 2, y - size / 3, size, size / 1.5f));

            // Additional cloud puffs
            float puffSize = size * 0.7f;
            g2d.fill(new Ellipse2D.Float(x - size / 3, y - size / 4, puffSize, puffSize * 0.8f));
            g2d.fill(new Ellipse2D.Float(x + size / 6, y - size / 5, puffSize * 0.9f, puffSize * 0.7f));
            g2d.fill(new Ellipse2D.Float(x - size / 8, y, puffSize * 0.6f, puffSize * 0.5f));

            // Soft outer glow
            Color softEdge = new Color(255, 255, 255, (int) Math.max(0, opacity / 4));
            g2d.setColor(softEdge);
            g2d.fill(new Ellipse2D.Float(x - size / 2 - 8, y - size / 3 - 5, size + 16, size / 1.5f + 10));
        }
    }

    // VendingMachine class
    class VendingMachine {
        float x, y;
        float fallDistance = 0; // 0 = far away (small), 1 = on ground (full size)
        float rotation = 0;
        float rotationSpeed;
        float velocityY = 9f;
        boolean onGround = false;
        int timeOnGround = 0;
        private static final float MAX_FALL_DISTANCE = WINDOW_HEIGHT + 100;
        private static final int BASE_WIDTH = 60;
        private static final int BASE_HEIGHT = 85;

        public VendingMachine(float x, float y) {
            this.x = x;
            this.y = y;
            this.rotationSpeed = (random.nextFloat() - 0.5f) * 0.04f;
        }

        public void update() {
            if (!onGround) {
                y += velocityY;
                fallDistance = Math.min(1.0f, (y + 100) / MAX_FALL_DISTANCE);
                rotation += rotationSpeed;

                // Slow down as approaching ground
                if (fallDistance > 0.8f) {
                    velocityY *= 0.98f;
                    rotationSpeed *= 0.95f;
                }

                // Check if reached ground
                if (y >= WINDOW_HEIGHT - 200) {
                    onGround = true;
                    y = WINDOW_HEIGHT - 200;
                    velocityY = 0;
                    rotationSpeed = 0;
                    rotation = 0; // settle upright
                }
            } else {
                timeOnGround++;
                // Gentle settling animation
                if (timeOnGround < 30) {
                    y += Math.sin(timeOnGround * 0.3f) * 0.5f;
                }
            }
        }

        private float getScale() {
            return 0.15f + (fallDistance * 0.85f);
        }

        private float getGroundY() {
            if (onGround)
                return y;

            float skyY = 80;
            float groundY = WINDOW_HEIGHT - 200;
            return skyY + (groundY - skyY) * fallDistance;
        }

        public void draw(Graphics2D g2d) {
            float scale = getScale();
            float currentWidth = BASE_WIDTH * scale;
            float currentHeight = BASE_HEIGHT * scale;
            float drawY = getGroundY();

            AffineTransform oldTransform = g2d.getTransform();
            g2d.translate(x, drawY);
            g2d.rotate(rotation);

            if (scale < 0.4f) {
                // Simple distant shape
                g2d.setColor(new Color(180, 140, 140, (int) (255 * Math.min(1.0f, scale * 3))));
                g2d.fill(new Rectangle2D.Float(-currentWidth / 2, -currentHeight / 2, currentWidth, currentHeight));
            } else {
                // Detailed vending machine
                // Main body
                g2d.setColor(VENDING_BASE);
                g2d.fill(new RoundRectangle2D.Float(-currentWidth / 2, -currentHeight / 2, currentWidth, currentHeight,
                        10 * scale, 10 * scale));

                // Front panel
                g2d.setColor(VENDING_ACCENT);
                g2d.fill(new RoundRectangle2D.Float(-currentWidth / 2 + 5 * scale, -currentHeight / 2 + 10 * scale,
                        currentWidth - 10 * scale, currentHeight / 2, 6 * scale, 6 * scale));

                // Glass section
                g2d.setColor(new Color(200, 240, 255, 100));
                g2d.fill(new RoundRectangle2D.Float(-currentWidth / 2 + 8 * scale, -currentHeight / 2 + 13 * scale,
                        currentWidth - 16 * scale, currentHeight / 2.5f, 4 * scale, 4 * scale));

                // Product shelves
                if (scale > 0.6f) {
                    g2d.setColor(new Color(255, 255, 255, 120));
                    for (int i = 0; i < 3; i++) {
                        g2d.fill(new Rectangle2D.Float(-currentWidth / 2 + 10 * scale,
                                -currentHeight / 4 + i * 8 * scale,
                                currentWidth - 20 * scale, 2 * scale));
                    }

                    // Selection buttons
                    g2d.setColor(new Color(100, 100, 100));
                    for (int i = 0; i < 2; i++) {
                        for (int j = 0; j < 3; j++) {
                            g2d.fill(new Ellipse2D.Float(-15 * scale + j * 10 * scale,
                                    5 * scale + i * 10 * scale,
                                    6 * scale, 6 * scale));
                        }
                    }

                    // Brand text
                    g2d.setColor(new Color(255, 255, 255, 180));
                    g2d.setFont(new Font("Arial", Font.BOLD, (int) (8 * scale)));
                    g2d.drawString("LOFI", -12 * scale, -currentHeight / 3);
                }

                // Coin slot and dispenser
                g2d.setColor(new Color(0, 0, 0, 150));
                g2d.fill(new RoundRectangle2D.Float(-10 * scale, currentHeight / 3 - 5 * scale,
                        20 * scale, 6 * scale, 3 * scale, 3 * scale));
            }

            g2d.setTransform(oldTransform);
        }

        public void drawShadow(Graphics2D g2d) {
            if (fallDistance < 0.6f)
                return;

            float scale = getScale();
            float shadowScale = scale * (fallDistance * fallDistance);
            float shadowOpacity = Math.min(60, 60 * shadowScale);

            // Add slight offset based on time for dynamic feel
            float offsetX = (float) Math.sin(time * 0.01) * 2;

            g2d.setColor(new Color(0, 0, 0, (int) shadowOpacity));
            g2d.fill(new Ellipse2D.Float(
                    x - BASE_WIDTH / 2 * shadowScale + offsetX,
                    WINDOW_HEIGHT - 125,
                    BASE_WIDTH * shadowScale,
                    BASE_HEIGHT / 4 * shadowScale));
        }
    }

    // Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            sideView animation = new sideView();

            frame.add(animation);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}