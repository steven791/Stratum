package org.stratum;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

public class Window {
    private final int width, height;
    private final String title;
    private long windowHandle;
    private float lastTime;

    private enum GameState {
        MAIN_MENU, WORLD_SELECT, GAME
    }

    private GameState currentState = GameState.MAIN_MENU;

    private Shader chunkShader, uiShader, outlineShader;
    private Matrix4f proj, uiProj, model;
    private Mesh crosshairMesh, buttonMesh;
    private BlockOutlineRenderer blockOutline;
    private TextRenderer textRenderer;

    private World world;
    private Camera camera;
    private Player player;
    private ItemManager itemManager;
    private boolean paused = false;

    private final List<MenuButton> mainMenuButtons = new ArrayList<>();
    private MenuButton mmPlay, mmQuit;

    private final List<MenuButton> worldSelectButtons = new ArrayList<>();
    private MenuButton wsNew, wsWorld1, wsWorld2, wsBack;

    private final List<MenuButton> pauseMenuButtons = new ArrayList<>();
    private MenuButton pmReturn, pmQuit;

    public Window(int width, int height, String title) {
        this.width = width;
        this.height = height;
        this.title = title;
    }

    public void run() {
        init();
        loop();
        cleanup();
    }

    private void init() {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit())
            throw new IllegalStateException("Unable to initialize GLFW");

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);

        windowHandle = glfwCreateWindow(width, height, title, 0, 0);
        if (windowHandle == 0)
            throw new RuntimeException("Failed to create the GLFW window");

        Input.init(windowHandle);

        glfwMakeContextCurrent(windowHandle);
        glfwSwapInterval(1);
        glfwShowWindow(windowHandle);

        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        TextureSystem.init();
        BlockRegistry.init();

        try {
            chunkShader = new Shader("chunk");
            uiShader = new Shader("ui");
            outlineShader = new Shader("outline");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load shaders. Check console for details.");
        }

        proj = new Matrix4f();
        uiProj = new Matrix4f();
        model = new Matrix4f();

        blockOutline = new BlockOutlineRenderer();
        textRenderer = new TextRenderer();

        // UI meshes
        float[] crosshairPositions = { -0.5f, -0.5f, 0.0f, 0.5f, -0.5f, 0.0f, 0.5f, 0.5f, 0.0f, -0.5f, 0.5f, 0.0f };
        float[] crosshairUVs = { 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f };
        float[] crosshairTexIds = { 0.0f, 0.0f, 0.0f, 0.0f };
        int[] crosshairIndices = { 0, 1, 2, 2, 3, 0 };
        crosshairMesh = new Mesh(crosshairPositions, crosshairUVs, crosshairTexIds, crosshairIndices);

        float[] buttonPositions = { 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f };
        float[] buttonUVs = { 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f };
        float[] buttonTexIds = { 0.0f, 0.0f, 0.0f, 0.0f };
        int[] buttonIndices = { 0, 1, 2, 2, 3, 0 };
        buttonMesh = new Mesh(buttonPositions, buttonUVs, buttonTexIds, buttonIndices);

        mmPlay = new MenuButton("Play", 0, 0, 200, 50);
        mmQuit = new MenuButton("Quit", 0, 0, 200, 50);
        mainMenuButtons.add(mmPlay);
        mainMenuButtons.add(mmQuit);

        wsNew = new MenuButton("New World", 0, 0, 200, 50);
        wsWorld1 = new MenuButton("World 1", 0, 0, 200, 50);
        wsWorld2 = new MenuButton("World 2", 0, 0, 200, 50);
        wsBack = new MenuButton("Back", 0, 0, 200, 50);
        worldSelectButtons.add(wsNew);
        worldSelectButtons.add(wsWorld1);
        worldSelectButtons.add(wsWorld2);
        worldSelectButtons.add(wsBack);

        pmReturn = new MenuButton("Return to Game", 0, 0, 200, 50);
        pmQuit = new MenuButton("Quit to Menu", 0, 0, 200, 50);
        pauseMenuButtons.add(pmReturn);
        pauseMenuButtons.add(pmQuit);
    }

    private void loop() {
        lastTime = (float) glfwGetTime();

        while (!glfwWindowShouldClose(windowHandle)) {
            float currentTime = (float) glfwGetTime();
            float dt = currentTime - lastTime;
            lastTime = currentTime;

            Input.update();
            glfwPollEvents();

            int[] w = new int[1], h = new int[1];
            glfwGetWindowSize(windowHandle, w, h);

            switch (currentState) {
                case MAIN_MENU -> updateMainMenu(w[0], h[0]);
                case WORLD_SELECT -> updateWorldSelect(w[0], h[0]);
                case GAME -> updateGame(dt);
            }

            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            glClearColor(0.53f, 0.81f, 0.92f, 1.0f);

            switch (currentState) {
                case MAIN_MENU -> renderMainMenu(w[0], h[0]);
                case WORLD_SELECT -> renderWorldSelect(w[0], h[0]);
                case GAME -> renderGame(w[0], h[0]);
            }

            if (currentState == GameState.GAME && paused)
                renderPauseMenu(w[0], h[0]);

            glfwSwapBuffers(windowHandle);
        }
    }

    private void updateButtonLayout(MenuButton btn, float x, float y, float w, float h) {
        btn.setPosition(x, y);
        btn.setSize(w, h);
    }

    private void checkHover(MenuButton btn, double mx, double my) {
        btn.setHovered(btn.isMouseOver(mx, my));
    }

    private void drawRect(float x, float y, float w, float h) {
        model.identity().translate(x, y, 0).scale(w, h, 1);
        uiShader.setUniform("model", model);
        buttonMesh.render();
    }

    private void updateMainMenu(int w, int h) {
        double[] mx = new double[1], my = new double[1];
        glfwGetCursorPos(windowHandle, mx, my);
        float centerX = w / 2.0f - 100;
        float startY = h / 2.0f - 50;

        updateButtonLayout(mmPlay, centerX, startY, 200, 50);
        updateButtonLayout(mmQuit, centerX, startY + 70, 200, 50);

        checkHover(mmPlay, mx[0], my[0]);
        checkHover(mmQuit, mx[0], my[0]);

        if (Input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_1)) {
            if (mmPlay.isHovered())
                currentState = GameState.WORLD_SELECT;
            else if (mmQuit.isHovered())
                glfwSetWindowShouldClose(windowHandle, true);
        }
    }

    private void renderMainMenu(int w, int h) {
        setupUIRender(w, h);
        renderButton(mmPlay, w, h);
        renderButton(mmQuit, w, h);
        uiShader.unbind();
    }

    private void updateWorldSelect(int w, int h) {
        double[] mx = new double[1], my = new double[1];
        glfwGetCursorPos(windowHandle, mx, my);
        float centerX = w / 2.0f - 100;
        float startY = h / 2.0f - 100;

        updateButtonLayout(wsNew, centerX, startY, 200, 50);
        updateButtonLayout(wsWorld1, centerX, startY + 60, 200, 50);
        updateButtonLayout(wsWorld2, centerX, startY + 120, 200, 50);
        updateButtonLayout(wsBack, centerX, startY + 190, 200, 50);

        checkHover(wsNew, mx[0], my[0]);
        checkHover(wsWorld1, mx[0], my[0]);
        checkHover(wsWorld2, mx[0], my[0]);
        checkHover(wsBack, mx[0], my[0]);

        if (Input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_1)) {
            if (wsNew.isHovered() || wsWorld1.isHovered() || wsWorld2.isHovered())
                loadWorld();
            else if (wsBack.isHovered())
                currentState = GameState.MAIN_MENU;
        }
    }

    private void renderWorldSelect(int w, int h) {
        setupUIRender(w, h);
        renderButton(wsNew, w, h);
        renderButton(wsWorld1, w, h);
        renderButton(wsWorld2, w, h);
        renderButton(wsBack, w, h);
        uiShader.unbind();
    }

    private void loadWorld() {
        world = new World(12345);

        // --- FIXED: Pre-generate chunks so we have something to stand on! ---
        int renderDistance = 4;
        for (int x = -renderDistance; x <= renderDistance; x++) {
            for (int z = -renderDistance; z <= renderDistance; z++) {
                world.getOrCreateChunk(x, z);
            }
        }
        // --------------------------------------------------------------------

        camera = new Camera(new Vector3f(0, 0, 0));
        float groundY = findGroundLevel(0, 0);

        // Spawn slightly above ground to avoid getting stuck
        player = new Player(camera, world, 0.5f, groundY + 1.0f, 0.5f);

        itemManager = new ItemManager();
        currentState = GameState.GAME;
        glfwSetInputMode(windowHandle, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
    }

    private void unloadWorld() {
        if (world != null) {
            world.cleanup();
        }
        if (blockOutline != null) {
            blockOutline.cleanup();
        }
        world = null;
        player = null;
        camera = null;
        currentState = GameState.MAIN_MENU;
        glfwSetInputMode(windowHandle, GLFW_CURSOR, GLFW_CURSOR_NORMAL);
    }

    private void updateGame(float dt) {
        if (Input.isKeyPressed(GLFW_KEY_ESCAPE)) {
            paused = !paused;
            glfwSetInputMode(windowHandle, GLFW_CURSOR, paused ? GLFW_CURSOR_NORMAL : GLFW_CURSOR_DISABLED);
        }
        if (!paused) {
            updatePlayer(dt);
            itemManager.update(dt, world, player);
            updateBlockInteraction();

            int scroll = (int) Input.getScrollY();
            if (scroll != 0) {
                player.getInventory().scroll(scroll);
            }
            for (int i = 0; i < 9; i++) {
                if (Input.isKeyPressed(GLFW_KEY_1 + i)) {
                    player.getInventory().select(i);
                }
            }
        } else {
            updatePauseMenu(width, height);
        }
    }

    private void renderGame(int w, int h) {
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);

        float aspect = (float) w / h;
        proj.identity().perspective((float) Math.toRadians(60), aspect, 0.1f, 1000.0f);

        chunkShader.bind();
        chunkShader.setUniform("projection", proj);
        chunkShader.setUniform("view", camera.getViewMatrix());

        TextureSystem.bind();

        renderScene(chunkShader);

        renderHand(w, h);

        chunkShader.unbind();

        if (!paused)
            renderBlockOutline();

        if (!paused) {
            setupUIRender(w, h);

            model.identity().translate(w / 2.0f, h / 2.0f, 0).scale(20, 20, 1);
            uiShader.setUniform("model", model);
            uiShader.setUniform("uColor", new Vector4f(1, 1, 1, 1));
            uiShader.setUniform("uUseTexture", 1);
            uiShader.setUniform("uTexture", 1);
            TextureSystem.bindCrosshair();
            crosshairMesh.render();

            renderHotbar(w, h);

            uiShader.unbind();
        }
    }

    private void renderHand(int w, int h) {
        byte heldBlock = player.getInventory().getSelectedBlock();
        if (heldBlock != BlockRegistry.AIR) {
            glClear(GL_DEPTH_BUFFER_BIT);

            Mesh mesh = itemManager.getOrCreateMesh(heldBlock);
            if (mesh != null) {
                float aspect = (float) w / h;
                Matrix4f handProj = new Matrix4f().perspective((float) Math.toRadians(60), aspect, 0.1f, 100f);
                chunkShader.setUniform("projection", handProj);
                chunkShader.setUniform("view", new Matrix4f());

                float bobX = (float) Math.sin(System.nanoTime() / 1e9f * 5.0f) * 0.05f;
                float bobY = (float) Math.abs(Math.cos(System.nanoTime() / 1e9f * 5.0f)) * 0.05f;
                if (player.getVelocity().lengthSquared() < 0.1f) {
                    bobX = 0;
                    bobY = 0;
                }

                model.identity()
                        .translate(0.5f + bobX, -0.6f + bobY, -1.0f)
                        .rotate((float) Math.toRadians(45), 0, 1, 0)
                        .rotate((float) Math.toRadians(20), 1, 0, 0)
                        .scale(0.5f);

                chunkShader.setUniform("model", model);
                mesh.render();
            }
        }
    }

    private void renderHotbar(int w, int h) {
        float slotSize = 50;
        float padding = 5;
        float totalWidth = (slotSize + padding) * 9;
        float startX = (w - totalWidth) / 2.0f;
        float y = h - slotSize - 20;

        for (int i = 0; i < 9; i++) {
            float x = startX + i * (slotSize + padding);

            if (i == player.getInventory().getSelectedSlot()) {
                uiShader.setUniform("uColor", new Vector4f(1.0f, 1.0f, 1.0f, 0.8f));
            } else {
                uiShader.setUniform("uColor", new Vector4f(0.0f, 0.0f, 0.0f, 0.5f));
            }
            uiShader.setUniform("uUseTexture", 0);
            drawRect(x, y, slotSize, slotSize);

            byte item = player.getInventory().getItem(i);
            if (item != BlockRegistry.AIR) {
                Vector4f color = new Vector4f(1, 1, 1, 1);
                if (item == BlockRegistry.GRASS)
                    color = new Vector4f(0.5f, 1.0f, 0.5f, 1);
                else if (item == BlockRegistry.DIRT)
                    color = new Vector4f(0.6f, 0.4f, 0.2f, 1);
                else if (item == BlockRegistry.STONE)
                    color = new Vector4f(0.6f, 0.6f, 0.6f, 1);
                else if (item == BlockRegistry.SAND)
                    color = new Vector4f(0.9f, 0.9f, 0.6f, 1);
                else if (item == BlockRegistry.BEDROCK)
                    color = new Vector4f(0.3f, 0.3f, 0.3f, 1);

                uiShader.setUniform("uColor", color);
                drawRect(x + 5, y + 5, slotSize - 10, slotSize - 10);

                int count = player.getInventory().getCount(i);
                if (count > 1) {
                    uiShader.unbind();
                    textRenderer.renderText(String.valueOf(count), x + 5, y + 5, w, h,
                            new Vector4f(1, 1, 1, 1));
                    uiShader.bind();
                }
            }
        }
    }

    private void renderScene(Shader shader) {
        // --- FIXED: Render chunks around the player dynamically ---
        int pChunkX = (int) Math.floor(player.getPosition().x / Chunk.CHUNK_SIZE);
        int pChunkZ = (int) Math.floor(player.getPosition().z / Chunk.CHUNK_SIZE);
        int renderDist = 4;

        for (int x = pChunkX - renderDist; x <= pChunkX + renderDist; x++) {
            for (int z = pChunkZ - renderDist; z <= pChunkZ + renderDist; z++) {
                // Use getOrCreateChunk so world generates as you walk
                Chunk c = world.getOrCreateChunk(x, z);
                if (c != null) {
                    model.identity().translate(c.getChunkX() * Chunk.CHUNK_SIZE, 0, c.getChunkZ() * Chunk.CHUNK_SIZE);
                    shader.setUniform("model", model);
                    c.render();
                }
            }
        }
        // --------------------------------------------------------
        itemManager.render(camera, shader);
    }

    private void updatePauseMenu(int w, int h) {
        double[] mx = new double[1], my = new double[1];
        glfwGetCursorPos(windowHandle, mx, my);
        float centerX = w / 2.0f - 100;
        float startY = h / 2.0f - 50;
        updateButtonLayout(pmReturn, centerX, startY, 200, 50);
        updateButtonLayout(pmQuit, centerX, startY + 70, 200, 50);
        checkHover(pmReturn, mx[0], my[0]);
        checkHover(pmQuit, mx[0], my[0]);
        if (Input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_1)) {
            if (pmReturn.isHovered()) {
                paused = false;
                glfwSetInputMode(windowHandle, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
            } else if (pmQuit.isHovered())
                unloadWorld();
        }
    }

    private void renderPauseMenu(int w, int h) {
        setupUIRender(w, h);
        model.identity().translate(0, 0, 0).scale(w, h, 1);
        uiShader.setUniform("model", model);
        uiShader.setUniform("uColor", new Vector4f(0, 0, 0, 0.7f));
        uiShader.setUniform("uUseTexture", 0);
        buttonMesh.render();
        renderButton(pmReturn, w, h);
        renderButton(pmQuit, w, h);
        uiShader.unbind();
    }

    private void setupUIRender(int w, int h) {
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        uiProj.identity().ortho(0, w, h, 0, -1, 1);
        uiShader.bind();
        uiShader.setUniform("projection", uiProj);
        uiShader.setUniform("view", new Matrix4f());
        uiShader.setUniform("uUseTexture", 0);
    }

    private void renderButton(MenuButton button, int w, int h) {
        model.identity().translate(button.getPosition().x, button.getPosition().y, 0).scale(button.getSize().x,
                button.getSize().y, 1);
        uiShader.setUniform("model", model);
        uiShader.setUniform("uColor", new Vector4f(0.0f, 0.0f, 0.0f, 1.0f));
        uiShader.setUniform("uUseTexture", 0);
        buttonMesh.render();
        uiShader.unbind();
        float textWidth = textRenderer.getTextWidth(button.getText());
        float textX = button.getPosition().x + (button.getSize().x - textWidth) / 2;
        float textY = button.getPosition().y + (button.getSize().y / 2) + 8;
        textRenderer.renderText(button.getText(), textX, textY, w, h, button.getTextColor());
        uiShader.bind();
    }

    private void updatePlayer(float dt) {
        float forward = 0, strafe = 0;
        if (Input.isKeyDown(GLFW_KEY_W))
            forward += 1;
        if (Input.isKeyDown(GLFW_KEY_S))
            forward -= 1;
        if (Input.isKeyDown(GLFW_KEY_A))
            strafe -= 1;
        if (Input.isKeyDown(GLFW_KEY_D))
            strafe += 1;
        player.moveRelative(forward, strafe);
        if (Input.isKeyPressed(GLFW_KEY_SPACE))
            player.jump();
        player.update(dt);
        camera.moveRotation(-(float) Input.getMouseDeltaY() * 0.1f, (float) Input.getMouseDeltaX() * 0.1f, 0);
    }

    private void updateBlockInteraction() {
        Vector3f origin = camera.getPosition();
        Vector3f direction = camera.getViewDirection();
        Raycast.RaycastResult result = Raycast.raycast(world, origin, direction, 5.0f);
        if (!result.hit)
            return;

        if (Input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_1)) {
            int chunkX = Math.floorDiv(result.blockPos.x, Chunk.CHUNK_SIZE);
            int chunkZ = Math.floorDiv(result.blockPos.z, Chunk.CHUNK_SIZE);
            Chunk c = world.getChunk(chunkX, chunkZ);
            if (c != null) {
                int localX = result.blockPos.x - (chunkX * Chunk.CHUNK_SIZE);
                int localZ = result.blockPos.z - (chunkZ * Chunk.CHUNK_SIZE);
                byte id = c.getBlock(localX, result.blockPos.y, localZ);
                if (id != BlockRegistry.AIR) {
                    BlockRegistry.BlockType blockType = BlockRegistry.get(id);
                    if (blockType.isBreakable()) {
                        world.setBlock(result.blockPos.x, result.blockPos.y, result.blockPos.z, BlockRegistry.AIR);
                        itemManager.spawnItem(result.blockPos.x, result.blockPos.y, result.blockPos.z, id);
                    }
                }
            }
        }

        if (Input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_2)) {
            byte selectedBlock = player.getInventory().getSelectedBlock();
            if (selectedBlock != BlockRegistry.AIR) {
                int placeX = result.blockPos.x + result.faceNormal.x;
                int placeY = result.blockPos.y + result.faceNormal.y;
                int placeZ = result.blockPos.z + result.faceNormal.z;
                float playerWidth = 0.6f;
                float playerHeight = 1.8f;
                Vector3f pPos = player.getPosition();
                boolean xOverlap = (pPos.x - playerWidth / 2 < placeX + 1) && (pPos.x + playerWidth / 2 > placeX);
                boolean yOverlap = (pPos.y < placeY + 1) && (pPos.y + playerHeight > placeY);
                boolean zOverlap = (pPos.z - playerWidth / 2 < placeZ + 1) && (pPos.z + playerWidth / 2 > placeZ);
                if (!(xOverlap && yOverlap && zOverlap)) {
                    world.setBlock(placeX, placeY, placeZ, selectedBlock);
                    player.getInventory().removeSelected(1);
                }
            }
        }
    }

    private void renderBlockOutline() {
        Vector3f origin = camera.getPosition();
        Vector3f direction = camera.getViewDirection();
        Raycast.RaycastResult result = Raycast.raycast(world, origin, direction, 5.0f);
        if (result.hit) {
            glLineWidth(2.0f);
            outlineShader.bind();
            outlineShader.setUniform("projection", proj);
            outlineShader.setUniform("view", camera.getViewMatrix());
            float offset = 0.001f;
            model.identity()
                    .translate(result.blockPos.x - offset, result.blockPos.y - offset, result.blockPos.z - offset)
                    .scale(1.0f + offset * 2, 1.0f + offset * 2, 1.0f + offset * 2);
            outlineShader.setUniform("model", model);
            outlineShader.setUniform("uColor", new Vector4f(0, 0, 0, 1));

            int face = 0;
            if (result.faceNormal.y > 0)
                face = 1;
            else if (result.faceNormal.y < 0)
                face = 0;
            else if (result.faceNormal.z > 0)
                face = 3;
            else if (result.faceNormal.z < 0)
                face = 2;
            else if (result.faceNormal.x > 0)
                face = 5;
            else if (result.faceNormal.x < 0)
                face = 4;

            blockOutline.render(face);
            outlineShader.unbind();
            glLineWidth(1.0f);
        }
    }

    private float findGroundLevel(int x, int z) {
        for (int y = Chunk.MAX_Y - 1; y >= Chunk.MIN_Y; y--) {
            int chunkX = Math.floorDiv(x, Chunk.CHUNK_SIZE);
            int chunkZ = Math.floorDiv(z, Chunk.CHUNK_SIZE);
            Chunk chunk = world.getChunk(chunkX, chunkZ);
            if (chunk != null) {
                int localX = x - (chunkX * Chunk.CHUNK_SIZE);
                int localZ = z - (chunkZ * Chunk.CHUNK_SIZE);
                if (chunk.getBlock(localX, y, localZ) != BlockRegistry.AIR)
                    return y + 1.0f;
            }
        }
        return 5.0f;
    }

    private void cleanup() {
        TextureSystem.cleanup();
        if (world != null)
            world.cleanup();
        if (chunkShader != null)
            chunkShader.cleanup();
        if (uiShader != null)
            uiShader.cleanup();
        if (outlineShader != null)
            outlineShader.cleanup();
        if (crosshairMesh != null)
            crosshairMesh.cleanup();
        if (buttonMesh != null)
            buttonMesh.cleanup();
        if (blockOutline != null)
            blockOutline.cleanup();
        if (textRenderer != null)
            textRenderer.cleanup();
        if (itemManager != null)
            itemManager.cleanup();
        glfwFreeCallbacks(windowHandle);
        glfwDestroyWindow(windowHandle);
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }
}