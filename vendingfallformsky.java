package projectCG;

import javax.swing.*;
import javax.swing.Timer;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class vendingfallformsky extends JPanel implements ActionListener {
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 600;
    JFrame frame = new JFrame("🎬 Cinematic Vending Machine Fall - Lofi Edition");

    private Timer gameTimer;
    private VendingMachine vendingMachine;
    private List<Cloud> clouds;
    private List<Particle> particles;
    private List<RainDrop> rainDrops;
    private Random random;
    private float time = 0;
    private boolean animationComplete = false;
    private float cameraShake = 0;

    // Enhanced lofi color palette
    private final Color[] SKY_GRADIENT = {
            new Color(255, 183, 197), // Soft pink
            new Color(173, 216, 255), // Light blue
            new Color(255, 218, 185), // Peach
            new Color(200, 230, 201) // Mint green
    };

    private final Color GROUND_COLOR = new Color(139, 195, 74);
    private final Color VENDING_BASE = new Color(66, 66, 66);
    private final Color VENDING_ACCENT = new Color(244, 67, 54);
    private final Color GOLD_ACCENT = new Color(255, 193, 7);

    public vendingfallformsky() {
        this.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        this.setBackground(SKY_GRADIENT[0]);
        this.setFocusable(true);

        // Initialize objects
        random = new Random();

        // Create vending machine
        vendingMachine = new VendingMachine(WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2);

        // Create atmospheric elements
        clouds = new ArrayList<>();
        particles = new ArrayList<>();
        rainDrops = new ArrayList<>();

        createAtmosphere();

        // Add mouse listener for restart
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                restartAnimation();
            }
        });

        // Start animation
        gameTimer = new Timer(16, this); // ~60 FPS
        gameTimer.start();
    }

    private void restartAnimation() {
        vendingMachine = new VendingMachine(WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2);
        clouds.clear();
        particles.clear();
        rainDrops.clear();

        createAtmosphere();
        animationComplete = false;
        time = 0;
        cameraShake = 0;
    }

    private void animationComplete() {
        if (!animationComplete) {
            gameTimer.stop();
            transitionToVendingMachine();
        }
    }

    private void createAtmosphere() {
        // Create volumetric clouds with depth layers
        for (int layer = 0; layer < 3; layer++) {
            for (int i = 0; i < 15; i++) {
                float angle = (float) (i * Math.PI * 2 / 15);
                float distance = 120 + layer * 80 + random.nextFloat() * 60;
                float x = WINDOW_WIDTH / 2 + (float) Math.cos(angle) * distance;
                float y = WINDOW_HEIGHT / 2 + (float) Math.sin(angle) * distance * 0.7f;

                clouds.add(new Cloud(x, y, 35 + random.nextFloat() * 50, layer));
            }
        }

        // Background atmospheric clouds
        for (int i = 0; i < 20; i++) {
            clouds.add(new Cloud(
                    random.nextFloat() * WINDOW_WIDTH * 1.5f - WINDOW_WIDTH * 0.25f,
                    random.nextFloat() * WINDOW_HEIGHT * 1.2f - WINDOW_HEIGHT * 0.1f,
                    20 + random.nextFloat() * 60,
                    3 // Background layer
            ));
        }

        // Create floating particles
        for (int i = 0; i < 50; i++) {
            particles.add(new Particle());
        }

        // Create gentle rain
        for (int i = 0; i < 30; i++) {
            rainDrops.add(new RainDrop());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Ultra-smooth rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // Apply camera shake for impact
        if (cameraShake > 0) {
            float shakeX = (random.nextFloat() - 0.5f) * cameraShake;
            float shakeY = (random.nextFloat() - 0.5f) * cameraShake;
            g2d.translate(shakeX, shakeY);
        }

        // Draw animated gradient sky
        drawCinematicSky(g2d);

        // Draw atmospheric layers
        drawBackgroundClouds(g2d);
        drawRain(g2d);
        drawParticles(g2d);

        // Draw ground with perspective
        if (vendingMachine.fallProgress > 0.2f) {
            drawPerspectiveGround(g2d);
        }

        // Draw main clouds with depth
        drawMainClouds(g2d);

        // Draw the hero - vending machine
        vendingMachine.draw(g2d);

        // Draw light rays and god rays
        drawLightRays(g2d);

        // Draw foreground effects
        drawForegroundEffects(g2d);

        animationComplete();

    }

    private void transitionToVendingMachine() {
        // Launch vending machine scene
        try {
            frame.setContentPane(new sideView());
            // Placeholder for transition - uncomment when LofiTaoBinVendingMachine is
            // available
        } catch (Exception e) {
            System.out.println("Transition scene not available yet");
        }
        frame.setVisible(true);
        frame.setResizable(false);
    }

    private void drawCinematicSky(Graphics2D g2d) {
        // Multi-layer animated gradient
        float timeOffset = time * 0.005f;

        // Base gradient
        Color sky1 = blendColors(SKY_GRADIENT[0], SKY_GRADIENT[1],
                (float) (Math.sin(timeOffset) * 0.5 + 0.5));
        Color sky2 = blendColors(SKY_GRADIENT[2], SKY_GRADIENT[3],
                (float) (Math.cos(timeOffset * 1.3) * 0.5 + 0.5));

        GradientPaint skyGradient = new GradientPaint(
                0, 0, sky1,
                0, WINDOW_HEIGHT, sky2);
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Add subtle radial gradient for depth
        float centerIntensity = 0.3f + (float) (Math.sin(timeOffset * 2) * 0.1);
        RadialGradientPaint radial = new RadialGradientPaint(
                WINDOW_WIDTH / 2, WINDOW_HEIGHT / 3,
                WINDOW_WIDTH * 0.8f,
                new float[] { 0f, 1f },
                new Color[] {
                        new Color(255, 255, 255, (int) (centerIntensity * 40)),
                        new Color(255, 255, 255, 0)
                });
        g2d.setPaint(radial);
        g2d.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
    }

    private void drawBackgroundClouds(Graphics2D g2d) {
        for (Cloud cloud : clouds) {
            if (cloud.layer == 3) { // Background clouds
                cloud.draw(g2d);
            }
        }
    }

    private void drawMainClouds(Graphics2D g2d) {
        // Draw clouds in layers for depth
        for (int layer = 2; layer >= 0; layer--) {
            for (Cloud cloud : clouds) {
                if (cloud.layer == layer) {
                    cloud.draw(g2d);
                }
            }
        }
    }

    private void drawPerspectiveGround(Graphics2D g2d) {
        float visibility = Math.min(1.0f, (vendingMachine.fallProgress - 0.2f) / 0.8f);
        float groundProgress = Math.min(1.0f, (vendingMachine.fallProgress - 0.3f) / 0.7f);

        // Ground starts small and expands to fill entire frame
        float maxGroundSize = Math.max(WINDOW_WIDTH, WINDOW_HEIGHT) * 2.5f;
        float groundSize = 200 + groundProgress * maxGroundSize;

        // Ground position moves down as we get closer
        float groundY = WINDOW_HEIGHT * 0.9f - (groundProgress * WINDOW_HEIGHT * 0.4f);

        // Create multiple expanding ground layers for realistic depth
        for (int i = 0; i < 5; i++) {
            float layerProgress = Math.max(0, groundProgress - i * 0.15f);
            if (layerProgress <= 0)
                continue;

            float layerSize = groundSize * (0.7f + i * 0.3f) * layerProgress;
            int baseAlpha = (int) (visibility * (150 - i * 25));

            // Color variations for different ground layers
            Color[] groundColors = {
                    new Color(139, 195, 74), // Grass green
                    new Color(101, 150, 45), // Darker green
                    new Color(85, 125, 35), // Forest green
                    new Color(70, 100, 30), // Deep green
                    new Color(55, 80, 25) // Very dark green
            };

            Color layerColor = new Color(
                    groundColors[i].getRed(),
                    groundColors[i].getGreen(),
                    groundColors[i].getBlue(),
                    Math.min(255, baseAlpha));
            g2d.setColor(layerColor);

            // Draw expanding ground that eventually fills the frame
            if (groundProgress > 0.7f) {
                // When very close, ground fills entire bottom area
                float fillHeight = (groundProgress - 0.7f) / 0.3f * WINDOW_HEIGHT;
                g2d.fillRect(0, (int) (WINDOW_HEIGHT - fillHeight), WINDOW_WIDTH, (int) fillHeight);
            } else {
                // Elliptical perspective ground
                g2d.fill(new Ellipse2D.Float(
                        WINDOW_WIDTH / 2 - layerSize / 2,
                        groundY - layerSize / 8,
                        layerSize,
                        layerSize / 4));
            }
        }

        // Add ground texture and details
        if (visibility > 0.4f && groundProgress > 0.2f) {
            // Scattered vegetation
            g2d.setColor(new Color(76, 175, 80, (int) (visibility * 120)));
            Random detailRandom = new Random(42); // Fixed seed for consistent positions

            int numDetails = Math.min(50, (int) (groundProgress * 100));
            for (int i = 0; i < numDetails; i++) {
                float angle = detailRandom.nextFloat() * (float) Math.PI * 2;
                float distance = detailRandom.nextFloat() * groundSize * 0.4f;
                float detailX = WINDOW_WIDTH / 2 + (float) Math.cos(angle) * distance;
                float detailY = groundY + (float) Math.sin(angle) * distance * 0.2f;

                if (detailX >= 0 && detailX <= WINDOW_WIDTH && detailY >= 0 && detailY <= WINDOW_HEIGHT) {
                    float detailSize = (2 + detailRandom.nextFloat() * 8) * visibility;
                    g2d.fill(new Ellipse2D.Float(detailX - detailSize / 2, detailY - detailSize / 2, detailSize,
                            detailSize));
                }
            }

            // Trees and larger features
            if (groundProgress > 0.5f) {
                for (int i = 0; i < 20; i++) {
                    float angle = i * (float) Math.PI / 10;
                    float treeDistance = groundSize * (0.2f + detailRandom.nextFloat() * 0.3f);
                    float treeX = WINDOW_WIDTH / 2 + (float) Math.cos(angle) * treeDistance;
                    float treeY = groundY + (float) Math.sin(angle) * treeDistance * 0.15f;

                    if (treeX >= -50 && treeX <= WINDOW_WIDTH + 50 && treeY >= 0 && treeY <= WINDOW_HEIGHT + 50) {
                        float treeHeight = (15 + detailRandom.nextFloat() * 25) * visibility * groundProgress;
                        float treeWidth = treeHeight * 0.3f;

                        // Tree trunk
                        g2d.setColor(new Color(101, 67, 33, (int) (visibility * 150)));
                        g2d.fill(new Rectangle2D.Float(treeX - treeWidth * 0.15f, treeY - treeHeight * 0.3f,
                                treeWidth * 0.3f, treeHeight * 0.6f));

                        // Tree foliage
                        g2d.setColor(new Color(34, 139, 34, (int) (visibility * 180)));
                        g2d.fill(new Ellipse2D.Float(treeX - treeWidth / 2, treeY - treeHeight, treeWidth,
                                treeHeight * 0.8f));
                    }
                }
            }
        }

        // Horizon line effect when ground fills frame
        if (groundProgress > 0.8f) {
            float horizonAlpha = (groundProgress - 0.8f) / 0.2f;
            GradientPaint horizon = new GradientPaint(
                    0, WINDOW_HEIGHT - (groundProgress * WINDOW_HEIGHT * 0.6f),
                    new Color(135, 206, 235, (int) (horizonAlpha * 100)),
                    0, WINDOW_HEIGHT, new Color(135, 206, 235, 0));
            g2d.setPaint(horizon);
            g2d.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
        }
    }

    private void drawRain(Graphics2D g2d) {
        for (RainDrop drop : rainDrops) {
            drop.draw(g2d);
        }
    }

    private void drawParticles(Graphics2D g2d) {
        for (Particle particle : particles) {
            particle.draw(g2d);
        }
    }

    private void drawLightRays(Graphics2D g2d) {
        if (vendingMachine.fallProgress > 0.4f) {
            // God rays effect
            Composite originalComposite = g2d.getComposite();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));

            for (int i = 0; i < 8; i++) {
                float angle = (float) (i * Math.PI / 4 + time * 0.002);
                float rayLength = 400;

                // Create simple ray without custom GradientPaint constructor
                Color rayStart = new Color(255, 255, 255, 60);
                Color rayEnd = new Color(255, 255, 255, 0);

                GradientPaint ray = new GradientPaint(
                        WINDOW_WIDTH / 2, WINDOW_HEIGHT / 3,
                        rayStart,
                        WINDOW_WIDTH / 2 + (float) Math.cos(angle) * rayLength,
                        WINDOW_HEIGHT / 3 + (float) Math.sin(angle) * rayLength,
                        rayEnd);

                g2d.setPaint(ray);
                Polygon rayShape = new Polygon();
                rayShape.addPoint((int) (WINDOW_WIDTH / 2), (int) (WINDOW_HEIGHT / 3));
                rayShape.addPoint((int) (WINDOW_WIDTH / 2 + Math.cos(angle - 0.1) * rayLength),
                        (int) (WINDOW_HEIGHT / 3 + Math.sin(angle - 0.1) * rayLength));
                rayShape.addPoint((int) (WINDOW_WIDTH / 2 + Math.cos(angle + 0.1) * rayLength),
                        (int) (WINDOW_HEIGHT / 3 + Math.sin(angle + 0.1) * rayLength));

                g2d.fill(rayShape);
            }

            g2d.setComposite(originalComposite);
        }
    }

    private void drawForegroundEffects(Graphics2D g2d) {
        Composite originalComposite = g2d.getComposite();

        // Lens flare effect
        if (vendingMachine.fallProgress > 0.7f) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));

            RadialGradientPaint flare = new RadialGradientPaint(
                    WINDOW_WIDTH * 0.8f, WINDOW_HEIGHT * 0.2f, 150,
                    new float[] { 0f, 0.5f, 1f },
                    new Color[] {
                            new Color(255, 255, 255, 100),
                            new Color(255, 218, 185, 60),
                            new Color(255, 255, 255, 0)
                    });
            g2d.setPaint(flare);
            g2d.fill(new Ellipse2D.Float(WINDOW_WIDTH * 0.8f - 75, WINDOW_HEIGHT * 0.2f - 75, 150, 150));
        }

        // Film grain effect
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.02f));
        g2d.setColor(Color.WHITE);
        for (int i = 0; i < 200; i++) {
            int x = random.nextInt(WINDOW_WIDTH);
            int y = random.nextInt(WINDOW_HEIGHT);
            g2d.fillRect(x, y, 1, 1);
        }

        g2d.setComposite(originalComposite);
    }

    private Color blendColors(Color c1, Color c2, float ratio) {
        ratio = Math.max(0, Math.min(1, ratio));
        return new Color(
                (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio),
                (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio),
                (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio),
                (int) (c1.getAlpha() * (1 - ratio) + c2.getAlpha() * ratio));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!animationComplete) {
            time++;

            // Update vending machine
            vendingMachine.update();

            // Update atmospheric elements
            for (Cloud cloud : clouds) {
                cloud.update(vendingMachine.x, vendingMachine.y, vendingMachine.fallProgress);
            }

            for (Particle particle : particles) {
                particle.update();
            }

            for (RainDrop drop : rainDrops) {
                drop.update();
            }

            // Camera shake when machine gets close to ground
            if (vendingMachine.fallProgress > 0.8f) {
                cameraShake = (vendingMachine.fallProgress - 0.8f) * 10;
            }

            // Check completion
            if (vendingMachine.fallProgress >= 1.0f) {
                animationComplete = true;
                cameraShake = 0;
            }
        }

        repaint();
    }

    // Enhanced Cloud class with volumetric effects
    class Cloud {
        float x, y, originalX, originalY;
        float size, originalSize;
        float opacity;
        float disperseAmount = 0;
        boolean isDispersing = false;
        int layer;
        float driftSpeed;
        float pulsePhase;

        public Cloud(float x, float y, float size, int layer) {
            this.x = this.originalX = x;
            this.y = this.originalY = y;
            this.size = this.originalSize = size;
            this.layer = layer;
            this.driftSpeed = 0.1f + random.nextFloat() * 0.3f;
            this.pulsePhase = random.nextFloat() * (float) Math.PI * 2;

            // Layer-based opacity
            switch (layer) {
                case 0:
                    opacity = 200;
                    break; // Foreground
                case 1:
                    opacity = 150;
                    break; // Middle
                case 2:
                    opacity = 100;
                    break; // Background
                case 3:
                    opacity = 60;
                    break; // Far background
            }
        }

        public void update(float vmX, float vmY, float fallProgress) {
            float distance = (float) Math.sqrt((x - vmX) * (x - vmX) + (y - vmY) * (y - vmY));

            if (distance < 120 && fallProgress < 0.7f && layer < 3) {
                isDispersing = true;
            }

            if (isDispersing) {
                float dirX = x - vmX;
                float dirY = y - vmY;
                float len = (float) Math.sqrt(dirX * dirX + dirY * dirY);

                if (len > 0) {
                    dirX /= len;
                    dirY /= len;

                    disperseAmount += 2.0f;
                    x = originalX + dirX * disperseAmount;
                    y = originalY + dirY * disperseAmount;

                    opacity = Math.max(0, opacity - disperseAmount * 1.5f);
                    size = originalSize + disperseAmount * 1.2f;
                }
            } else {
                // Natural cloud movement
                x += (float) Math.sin(time * 0.008 + pulsePhase) * driftSpeed;
                y += (float) Math.cos(time * 0.006 + pulsePhase * 1.3) * driftSpeed * 0.7f;

                // Breathing effect
                float breathe = (float) Math.sin(time * 0.02 + pulsePhase) * 0.1f;
                size = originalSize * (1.0f + breathe);
            }
        }

        public void draw(Graphics2D g2d) {
            if (opacity <= 0)
                return;

            float layerAlpha = opacity * (1.0f - layer * 0.2f);
            if (layerAlpha <= 0)
                return;

            // Multiple cloud puffs with soft edges
            Color cloudColor = new Color(255, 255, 255, (int) layerAlpha);

            // Soft outer glow
            g2d.setColor(new Color(255, 255, 255, (int) (layerAlpha * 0.3f)));
            g2d.fill(new Ellipse2D.Float(x - size / 2 - 8, y - size / 3 - 6, size + 16, size * 0.7f + 12));

            // Main cloud body
            g2d.setColor(cloudColor);
            g2d.fill(new Ellipse2D.Float(x - size / 2, y - size / 3, size, size * 0.65f));
            g2d.fill(new Ellipse2D.Float(x - size / 3, y - size / 4, size * 0.8f, size * 0.55f));
            g2d.fill(new Ellipse2D.Float(x + size / 8, y - size / 6, size * 0.7f, size * 0.5f));
            g2d.fill(new Ellipse2D.Float(x - size / 6, y + size / 8, size * 0.6f, size * 0.4f));

            // Highlight for volume
            g2d.setColor(new Color(255, 255, 255, (int) (layerAlpha * 0.6f)));
            g2d.fill(new Ellipse2D.Float(x - size / 4, y - size / 5, size * 0.5f, size * 0.35f));
        }
    }

    // Particle system for atmosphere
    class Particle {
        float x, y, vx, vy, life, maxLife, size;
        Color color;

        public Particle() {
            reset();
        }

        private void reset() {
            x = random.nextFloat() * WINDOW_WIDTH * 1.5f;
            y = random.nextFloat() * WINDOW_HEIGHT * 1.5f;
            vx = (random.nextFloat() - 0.5f) * 0.5f;
            vy = (random.nextFloat() - 0.5f) * 0.3f;
            maxLife = life = 200 + random.nextFloat() * 300;
            size = 1 + random.nextFloat() * 3;

            int colorChoice = random.nextInt(4);
            color = new Color(
                    SKY_GRADIENT[colorChoice].getRed(),
                    SKY_GRADIENT[colorChoice].getGreen(),
                    SKY_GRADIENT[colorChoice].getBlue(),
                    100);
        }

        public void update() {
            x += vx;
            y += vy;
            life--;

            // Gentle floating motion
            vx += (float) Math.sin(time * 0.01 + x * 0.001) * 0.01f;
            vy += (float) Math.cos(time * 0.008 + y * 0.001) * 0.01f;

            if (life <= 0 || x < -50 || x > WINDOW_WIDTH + 50 || y < -50 || y > WINDOW_HEIGHT + 50) {
                reset();
            }
        }

        public void draw(Graphics2D g2d) {
            float alpha = (life / maxLife) * (color.getAlpha() / 255.0f);
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                    (int) (alpha * 80)));

            g2d.fill(new Ellipse2D.Float(x - size / 2, y - size / 2, size, size));
        }
    }

    // Rain drops for atmosphere
    class RainDrop {
        float x, y, length, speed, opacity;

        public RainDrop() {
            reset();
        }

        private void reset() {
            x = random.nextFloat() * WINDOW_WIDTH * 1.2f - WINDOW_WIDTH * 0.1f;
            y = -10;
            length = 5 + random.nextFloat() * 15;
            speed = 2 + random.nextFloat() * 3;
            opacity = 20 + random.nextFloat() * 40;
        }

        public void update() {
            y += speed;
            x += (float) Math.sin(time * 0.01 + x * 0.001) * 0.2f;

            if (y > WINDOW_HEIGHT + length) {
                reset();
            }
        }

        public void draw(Graphics2D g2d) {
            g2d.setColor(new Color(173, 216, 255, (int) opacity));
            g2d.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine((int) x, (int) y, (int) x, (int) (y + length));
        }
    }

    // Enhanced VendingMachine with premium effects
    class VendingMachine {
        float x, y;
        float fallProgress = 0;
        float rotation = 0;
        float rotationSpeed = 0.03f;
        float wobblePhase = 0;

        public VendingMachine(float x, float y) {
            this.x = x;
            this.y = y;
        }

        public void update() {
            fallProgress += 0.015f; // Slower, more cinematic

            rotation += rotationSpeed;
            rotationSpeed *= 0.998f; // Gradual slow down

            wobblePhase += 0.1f;

            // Air current effects
            x += (float) Math.sin(fallProgress * Math.PI * 2) * 0.8f;
            y += (float) Math.cos(fallProgress * Math.PI * 1.3) * 0.5f;
        }

        public void draw(Graphics2D g2d) {
            float scale = 1.2f - (fallProgress * 1.1f);
            if (scale <= 0.05f)
                scale = 0.05f;

            float width = 90 * scale;
            float height = 140 * scale;

            Composite originalComposite = g2d.getComposite();

            // Motion blur when moving fast
            if (fallProgress > 0.3f && fallProgress < 0.9f) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                drawVendingMachineBody(g2d, width, height, 3, 5);
                g2d.setComposite(originalComposite);
            }

            drawVendingMachineBody(g2d, width, height, 0, 0);
        }

        private void drawVendingMachineBody(Graphics2D g2d, float width, float height, float offsetX, float offsetY) {
            float scale = width / 90.0f;

            AffineTransform oldTransform = g2d.getTransform();
            g2d.translate(x + offsetX, y + offsetY);
            g2d.rotate(rotation);

            if (scale > 0.4f) {
                // Detailed vending machine

                // Drop shadow
                g2d.setColor(new Color(0, 0, 0, (int) (50 * scale)));
                g2d.fill(new RoundRectangle2D.Float(-width / 2 + 3, -height / 2 + 3, width, height, 12 * scale,
                        12 * scale));

                // Main body with gradient
                GradientPaint bodyGradient = new GradientPaint(
                        -width / 2, -height / 2, new Color(90, 90, 90),
                        width / 2, height / 2, new Color(45, 45, 45));
                g2d.setPaint(bodyGradient);
                g2d.fill(new RoundRectangle2D.Float(-width / 2, -height / 2, width, height, 12 * scale, 12 * scale));

                // Metallic edge highlight
                g2d.setColor(new Color(150, 150, 150, 180));
                g2d.setStroke(new BasicStroke(2 * scale, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.draw(new RoundRectangle2D.Float(-width / 2, -height / 2, width, height, 12 * scale, 12 * scale));

                // Red front panel with glass effect
                GradientPaint panelGradient = new GradientPaint(
                        -width / 2 + 8 * scale, -height / 2 + 15 * scale,
                        new Color(244, 67, 54, 220),
                        width / 2 - 8 * scale, height / 2 - 15 * scale,
                        new Color(198, 40, 40, 180));
                g2d.setPaint(panelGradient);
                g2d.fill(new RoundRectangle2D.Float(-width / 2 + 8 * scale, -height / 2 + 15 * scale,
                        width - 16 * scale, height * 0.7f, 8 * scale, 8 * scale));

                // Glass reflection
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.fill(new RoundRectangle2D.Float(-width / 2 + 12 * scale, -height / 2 + 20 * scale,
                        width * 0.3f, height * 0.5f, 4 * scale, 4 * scale));

                if (scale > 0.6f) {
                    // Product display grid
                    g2d.setColor(new Color(255, 255, 255, 180));
                    for (int i = 0; i < 4; i++) {
                        for (int j = 0; j < 5; j++) {
                            float btnSize = 8 * scale;
                            float btnX = -30 * scale + j * 12 * scale;
                            float btnY = -45 * scale + i * 18 * scale;

                            // Product slot with mini gradient
                            GradientPaint btnGradient = new GradientPaint(
                                    btnX, btnY, new Color(255, 255, 255, 200),
                                    btnX + btnSize, btnY + btnSize, new Color(200, 200, 255, 150));
                            g2d.setPaint(btnGradient);
                            g2d.fill(new RoundRectangle2D.Float(btnX, btnY, btnSize, btnSize, 2 * scale, 2 * scale));

                            // Mini product simulation
                            if (random.nextFloat() > 0.3f) {
                                Color[] productColors = {
                                        new Color(255, 193, 7), new Color(76, 175, 80),
                                        new Color(33, 150, 243), new Color(156, 39, 176)
                                };
                                g2d.setColor(productColors[random.nextInt(productColors.length)]);
                                g2d.fill(new Ellipse2D.Float(btnX + 2 * scale, btnY + 2 * scale,
                                        btnSize - 4 * scale, btnSize - 4 * scale));
                            }
                        }
                    }

                    // Control panel
                    g2d.setColor(new Color(33, 33, 33));
                    g2d.fill(new RoundRectangle2D.Float(-25 * scale, 20 * scale, 50 * scale, 35 * scale, 5 * scale,
                            5 * scale));

                    // Digital display
                    g2d.setColor(new Color(0, 255, 100, 200));
                    g2d.fill(new RoundRectangle2D.Float(-20 * scale, 25 * scale, 40 * scale, 12 * scale, 2 * scale,
                            2 * scale));

                    // Coin slot with metallic shine
                    GradientPaint coinSlot = new GradientPaint(
                            -12 * scale, 42 * scale, new Color(150, 150, 150),
                            12 * scale, 50 * scale, new Color(80, 80, 80));
                    g2d.setPaint(coinSlot);
                    g2d.fill(new RoundRectangle2D.Float(-12 * scale, 42 * scale, 24 * scale, 8 * scale, 4 * scale,
                            4 * scale));

                    // Dispensing area
                    g2d.setColor(new Color(20, 20, 20));
                    g2d.fill(new RoundRectangle2D.Float(-20 * scale, height / 2 - 25 * scale, 40 * scale, 15 * scale,
                            5 * scale, 5 * scale));
                }

                // Brand logo area
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fill(new RoundRectangle2D.Float(-25 * scale, -height / 2 + 20 * scale, 50 * scale, 25 * scale,
                        8 * scale, 8 * scale));

                // Fake logo
                g2d.setColor(new Color(244, 67, 54));
                g2d.setFont(new Font("Arial", Font.BOLD, (int) (12 * scale)));
                if (scale > 0.7f) {
                    FontMetrics fm = g2d.getFontMetrics();
                    String logo = "VEND-O";
                    int logoWidth = fm.stringWidth(logo);
                    g2d.drawString(logo, -logoWidth / 2, -height / 2 + 35 * scale);
                }

                // Corner details
                g2d.setColor(new Color(GOLD_ACCENT.getRed(), GOLD_ACCENT.getGreen(), GOLD_ACCENT.getBlue(), 150));
                g2d.fill(new Ellipse2D.Float(-width / 2 + 5 * scale, -height / 2 + 5 * scale, 8 * scale, 8 * scale));
                g2d.fill(new Ellipse2D.Float(width / 2 - 13 * scale, -height / 2 + 5 * scale, 8 * scale, 8 * scale));

            } else if (scale > 0.2f) {
                // Medium distance - simplified version
                g2d.setColor(new Color(70, 70, 70, (int) (255 * Math.min(1.0f, scale * 3))));
                g2d.fill(new RoundRectangle2D.Float(-width / 2, -height / 2, width, height, 6 * scale, 6 * scale));

                g2d.setColor(new Color(244, 67, 54, (int) (200 * scale)));
                g2d.fill(new RoundRectangle2D.Float(-width / 2 + 4 * scale, -height / 2 + 8 * scale,
                        width - 8 * scale, height * 0.6f, 4 * scale, 4 * scale));
            } else {
                // Far distance - just a dark square
                g2d.setColor(new Color(50, 50, 50, (int) (255 * Math.min(1.0f, scale * 8))));
                g2d.fill(new Rectangle2D.Float(-width / 2, -height / 2, width, height));
            }

            // Atmospheric glow when machine is prominent
            if (scale > 0.5f) {
                Composite originalComposite = g2d.getComposite();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f * scale));
                RadialGradientPaint glow = new RadialGradientPaint(
                        0, 0, Math.max(width, height) * 0.8f,
                        new float[] { 0f, 1f },
                        new Color[] {
                                new Color(244, 67, 54, 100),
                                new Color(244, 67, 54, 0)
                        });
                g2d.setPaint(glow);
                g2d.fill(new Ellipse2D.Float(-width * 0.8f, -height * 0.8f, width * 1.6f, height * 1.6f));
                g2d.setComposite(originalComposite);
            }

            g2d.setTransform(oldTransform);
        }
    }

    public void stopAnimation() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'stopAnimation'");
    }
}