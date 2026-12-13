package com.yourname.cwebplacement;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyMapping openGui;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(CwebPlacement.MOD_ID, "main"));

    public static void register() {
        openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cwebplacement.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                CATEGORY
        ));
    }
}