package io.github.wkeremtech.sundial.test;

import io.github.wkeremtech.sundial.Sundial;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("gamerule advance_time false");
            server.runCommand("time set 6000");
            context.waitTicks(30);
            check(text(context).startsWith("Day 1  12:00  bed in 5:2"), "noon: " + text(context));
            context.takeScreenshot("noon");
            server.runCommand("time set 13000");
            context.waitTicks(30);
            check(text(context).contains("19:00  morning in 9:10  full moon"), "evening: " + text(context));
            context.takeScreenshot("evening");
            server.runCommand("time set 30000");
            server.runCommand("weather thunder");
            context.waitFor(mc -> mc.level.isThundering(), 400);
            context.waitTicks(3);
            check(text(context).contains("Day 2") && text(context).contains("storm"), "storm: " + text(context));
            server.runCommand("execute in minecraft:the_nether run tp @p 0 100 0");
            context.waitFor(mc -> mc.level != null && mc.level.dimension().identifier().getPath().equals("the_nether"), 600);
            context.waitTicks(5);
            check(text(context).isEmpty(), "hidden in the Nether");
        }
    }

    private static String text(ClientGameTestContext context) {
        return context.computeOnClient(mc -> Sundial.line() == null ? "" : Sundial.line().getString());
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
