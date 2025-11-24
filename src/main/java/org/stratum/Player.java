package org.stratum;

import org.joml.Vector3f;

public class Player {
    private static final float GRAVITY = -32.0f; // blocks per second squared
    private static final float JUMP_VELOCITY = 10.0f;
    private static final float PLAYER_WIDTH = 0.6f;
    private static final float PLAYER_HEIGHT = 1.8f;
    private static final float PLAYER_EYE_HEIGHT = 1.62f;
    private static final float MOVE_SPEED = 4.3f; // Minecraft-like speed

    private final Vector3f position;
    private final Vector3f velocity;
    private final Camera camera;
    private final World world;
    private final Inventory inventory;

    private boolean onGround;
    private boolean isSprinting;

    public Player(Camera camera, World world, float x, float y, float z) {
        this.camera = camera;
        this.world = world;
        this.position = new Vector3f(x, y, z);
        this.velocity = new Vector3f(0, 0, 0);
        this.onGround = false;
        this.inventory = new Inventory();
    }

    public void update(float dt) {
        // Apply gravity
        velocity.y += GRAVITY * dt;

        // Move and handle collisions
        move(velocity.x * dt, velocity.y * dt, velocity.z * dt);

        // Ground friction
        if (onGround) {
            velocity.x *= 0.5f;
            velocity.z *= 0.5f;
        }

        // Update camera to follow player's eye position
        camera.setPosition(position.x, position.y + PLAYER_EYE_HEIGHT, position.z);
    }

    public void moveRelative(float forward, float strafe) {
        if (!onGround) {
            forward *= 0.2f; // Air control
            strafe *= 0.2f;
        }

        isSprinting = Input.isKeyDown(org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL) && forward > 0;
        float speed = isSprinting ? MOVE_SPEED * 1.5f : MOVE_SPEED;
        float yaw = (float) Math.toRadians(camera.getRotation().y);

        // FIXED: Negated forward direction to fix W/S being backwards
        float moveX = (strafe * (float) Math.cos(yaw) + forward * (float) Math.sin(yaw)) * speed;
        float moveZ = (strafe * (float) Math.sin(yaw) - forward * (float) Math.cos(yaw)) * speed;

        // Normalize movement vector to prevent faster diagonal movement
        float length = (float) Math.sqrt(moveX * moveX + moveZ * moveZ);
        if (length > speed) {
            moveX = (moveX / length) * speed;
            moveZ = (moveZ / length) * speed;
        }

        velocity.x = moveX;
        velocity.z = moveZ;
    }

    public void jump() {
        if (onGround) {
            velocity.y = JUMP_VELOCITY;
            onGround = false;
        }
    }

    private void move(float dx, float dy, float dz) {
        AABB playerBox = getBoundingBox();

        // Move Y first (vertical)
        if (dy != 0) {
            AABB testBox = playerBox.offset(0, dy, 0);
            if (!collidesWithWorld(testBox)) {
                position.y += dy;
                onGround = false;
            } else {
                // Hit ceiling or ground
                if (dy < 0)
                    onGround = true;
                velocity.y = 0;
            }
        }

        // Move X
        if (dx != 0) {
            playerBox = getBoundingBox();
            AABB testBox = playerBox.offset(dx, 0, 0);
            if (!collidesWithWorld(testBox)) {
                position.x += dx;
            } else {
                velocity.x = 0;
            }
        }

        // Move Z
        if (dz != 0) {
            playerBox = getBoundingBox();
            AABB testBox = playerBox.offset(0, 0, dz);
            if (!collidesWithWorld(testBox)) {
                position.z += dz;
            } else {
                velocity.z = 0;
            }
        }
    }

    private boolean collidesWithWorld(AABB box) {
        int minX = (int) Math.floor(box.min.x);
        int minY = (int) Math.floor(box.min.y);
        int minZ = (int) Math.floor(box.min.z);
        int maxX = (int) Math.floor(box.max.x);
        int maxY = (int) Math.floor(box.max.y);
        int maxZ = (int) Math.floor(box.max.z);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (isBlockSolid(x, y, z)) {
                        AABB blockBox = new AABB(
                                new Vector3f(x, y, z),
                                new Vector3f(x + 1, y + 1, z + 1));
                        if (box.intersects(blockBox)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isBlockSolid(int x, int y, int z) {
        int chunkX = Math.floorDiv(x, Chunk.CHUNK_SIZE);
        int chunkZ = Math.floorDiv(z, Chunk.CHUNK_SIZE);
        Chunk chunk = world.getChunk(chunkX, chunkZ);

        if (chunk == null)
            return false;

        int localX = x - (chunkX * Chunk.CHUNK_SIZE);
        int localZ = z - (chunkZ * Chunk.CHUNK_SIZE);
        byte blockId = chunk.getBlock(localX, y, localZ);

        if (blockId == BlockRegistry.AIR)
            return false;

        BlockRegistry.BlockType type = BlockRegistry.get(blockId);
        return type.isSolid();
    }

    public AABB getBoundingBox() {
        float hw = PLAYER_WIDTH / 2.0f;
        return new AABB(
                new Vector3f(position.x - hw, position.y, position.z - hw),
                new Vector3f(position.x + hw, position.y + PLAYER_HEIGHT, position.z + hw));
    }

    public Vector3f getPosition() {
        return position;
    }

    public Camera getCamera() {
        return camera;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Vector3f getVelocity() {
        return velocity;
    }
}
