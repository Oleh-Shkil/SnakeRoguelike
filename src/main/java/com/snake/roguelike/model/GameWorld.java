package com.snake.roguelike.model;

import java.util.*;

import static com.snake.roguelike.model.GameState.*;
import static java.lang.Math.max;
import static java.util.Collections.emptySet;

public class GameWorld {
    private final int width;
    private final int height;
    private final Snake snake;
    private final Set<Point> obstacles;
    private GameState state;
    private int score;
    private long ticksElapsed;
    private int pendingGrowth;
    private Item currentItem;
    private final ItemSpawner itemSpawner;
    private final Map<EffectType, StatusEffect> activeEffects = new EnumMap<>(EffectType.class);
    private boolean isIceDrifting = false;

    GameWorld(int width, int height, Snake snake, Set<Point> obstacles, GameState initialState, ItemSpawner itemSpawner) {
        if (width < 10)
            throw new IllegalArgumentException("width must be at least 10");

        if (height < 10)
            throw new IllegalArgumentException("height must be at least 10");

        this.snake = Objects.requireNonNull(snake, "snake must not be null");
        this.obstacles = Set.copyOf(Objects.requireNonNull(obstacles, "obstacles must not be null"));
        this.state = Objects.requireNonNull(initialState, "initial state must not be null");
        this.width = width;
        this.height = height;
        this.itemSpawner = itemSpawner;
    }

    GameWorld(int width, int height, Snake snake, Set<Point> obstacles, GameState initialState) {
        this(width, height, snake, obstacles, initialState, new ItemSpawner(new Random()));
    }

    public static GameWorld createDefault(int width, int height, LevelGenerator generator, int obstaclesCount) {
        Point center = new Point(width / 2, height / 2);

        Snake snake = new Snake(center, 3, Direction.RIGHT);
        Set<Point> validObstacles = generator.generateValidLevel(obstaclesCount, center, 100);
        GameWorld world = new GameWorld(width, height, snake, validObstacles, GameState.READY);

        world.spawnInitialItem();
        return world;
    }

    public void tick(Direction requestedDirection) {
        if (this.state != PLAYING)
            return;

        Direction effectiveDirection = resolveEffectiveDirection(requestedDirection, snake.getDirection());
        snake.setDirection(effectiveDirection);

        Point currentHead = snake.getHead();
        Point nextHead = calculateNextHead(currentHead, effectiveDirection);

        boolean isItemCollected = (currentItem != null && nextHead.equals(currentItem.position()));
        boolean willGrow = (isItemCollected && currentItem.growthSegments() > 0) || pendingGrowth > 0;

        if (validateCollisions(nextHead, willGrow) == GAME_OVER) {
            this.state = GAME_OVER;
            return;
        }

        snake.move(nextHead, willGrow);
        this.ticksElapsed = this.ticksElapsed + 1;

        if (isItemCollected) {
            score += currentItem.scoreBonus();

            int extraGrowth = currentItem.growthSegments() - (willGrow ? 1 : 0);
            pendingGrowth += max(0, extraGrowth);

            switch(currentItem) {
                case Item.NormalApple apple: {
                    break;
                }
                case Item.CursedApple cursed: {
                    applyEffect(EffectType.fromDebuff(cursed.debuff()), cursed.durationTicks());
                    break;
                }
                case Item.BonusBerry berry: {
                    applyEffect(EffectType.fromBonus(berry.bonus()), berry.durationTicks());
                    break;
                }
                case Item.MysteryOrb orb: {
                    Random random = new Random();
                    EffectType[] allEffects = EffectType.values();
                    EffectType chosen = allEffects[random.nextInt(allEffects.length)];
                    applyEffect(chosen, 40);
                    break;
                }
            }

            Set<Point> activeItemsSet = new HashSet<>();

            Optional<Item> newItem = this.itemSpawner.spawnRandomItem(width, height, snake, obstacles, activeItemsSet);

            currentItem = newItem.orElse(null);
        } else if (willGrow && pendingGrowth > 0) {
            pendingGrowth--;
        }

        tickEffects();
    }

    public void start() {
        if (this.state == READY)
            this.state = PLAYING;
    }

    public void togglePause() {
        if (this.state == PLAYING)
            this.state = PAUSED;
        else if(this.state == PAUSED)
            this.state = PLAYING;
    }

    public GameWorld restart(LevelGenerator generator, int obstacleCount) {
        GameWorld newWorld = createDefault(width, height, generator, obstacleCount);
        newWorld.start();
        return newWorld;
    }

    void  spawnInitialItem() {
        Optional<Item> item = this.itemSpawner.spawnRandomItem(width, height, snake, obstacles, emptySet());
        this.currentItem = item.orElse(null);
    }

    void setItemForTesting(Item item) {
        this.currentItem = item;
    }

    Direction resolveEffectiveDirection(Direction requestedDir, Direction currentDir) {
        Direction targetDir = (requestedDir != null) && (requestedDir != currentDir.inverted()) ? requestedDir : currentDir;

        if (hasEffect(EffectType.INVERTED_CONTROLS) && requestedDir != null) {
            Direction inverted = requestedDir.inverted();

            if (!currentDir.isOpposite(inverted)) {
                targetDir = inverted;
            } else {
                targetDir = currentDir;
            }
        }
        if (hasEffect(EffectType.ICE_DRIFT)) {
            if (targetDir != currentDir) {
                if (!isIceDrifting) {
                    isIceDrifting = true;
                    return currentDir;
                } else {
                    isIceDrifting = false;
                    return targetDir;
                }
            } else {
                isIceDrifting = false;
                return currentDir;
            }
        } else {
            isIceDrifting = false;
            return targetDir;
        }

    }

    public boolean hasEffect(EffectType type) {
        return activeEffects.containsKey(type);
    }

    public void applyEffect(EffectType type, int durationTicks) {
        if (activeEffects.containsKey(type)) {
            StatusEffect existing = activeEffects.get(type);

            StatusEffect updated = existing.extend(durationTicks);

            activeEffects.put(type, updated);
        } else {
            StatusEffect newEffect = new StatusEffect(type, durationTicks);
            activeEffects.put(type, newEffect);
        }
    }

    Point calculateNextHead(Point currentHead, Direction effectiveDir) {
        Point rawHead = currentHead.move(effectiveDir);

        if (hasEffect(EffectType.GHOST_MODE)) {
            int wrappedX = (rawHead.x() % width + width) % width;
            int wrappedY = (rawHead.y() % height + height) % height;
            return new Point(wrappedX, wrappedY);
        } else {
            return rawHead;
        }
    }

    GameState validateCollisions(Point nextHead, boolean willGrow) {
        if (hasEffect(EffectType.GHOST_MODE))
            return PLAYING;

        if (!nextHead.isWithinBounds(width, height))
            return GAME_OVER;

        if (obstacles.contains(nextHead))
            return GAME_OVER;

        if (snake.willCollideWithSelf(nextHead, willGrow))
            return GAME_OVER;

        return PLAYING;
    }

    private void tickEffects() {
        activeEffects.replaceAll(((effectType, statusEffect) -> statusEffect.decrement()));

        activeEffects.values().removeIf(StatusEffect::isExpired);

        if (!hasEffect(EffectType.GHOST_MODE) &&  obstacles.contains(snake.getHead())) {
            this.state = GAME_OVER;
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public GameState getState() {
        return this.state;
    }

    public int getScore() {
        return this.score;
    }

    public long getTicksElapsed() {
        return this.ticksElapsed;
    }

    public Snake getSnake() {
        return this.snake;
    }

    public Set<Point> getObstacles() {
        return Collections.unmodifiableSet(this.obstacles);
    }

    public Optional<Item> getCurrentItem() {
        return Optional.ofNullable(this.currentItem);
    }

    public Map<EffectType, StatusEffect> getActiveEffects() {
        return Collections.unmodifiableMap(this.activeEffects);
    }
}