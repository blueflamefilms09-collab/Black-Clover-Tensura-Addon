package com.newuniverse.nusmp.vfx.client.flow;
import com.newuniverse.nusmp.vfx.VfxShape; import com.newuniverse.nusmp.vfx.client.*;
public final class FlowDraw { public static final int CAP = 1; public static boolean has(VfxShape s) { return false; } public static boolean takes(VfxInstance i) { return false; } public static boolean render(VfxInstance i, VfxRenderContext c, VfxVertexBuffer b) { return false; } public static int planCost(double d) { return 0; } }
