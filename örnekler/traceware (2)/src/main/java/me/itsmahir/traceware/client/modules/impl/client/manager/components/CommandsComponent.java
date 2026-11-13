package me.itsmahir.traceware.client.modules.impl.client.manager.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.StringSetting;
import me.itsmahir.traceware.api.utils.text.FormattingUtils;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;

public class CommandsComponent extends ManagerComponent {

    public CategorySetting watermarkCategory;
    public BooleanSetting watermark;
    public StringSetting watermarkText;
    public StringSetting opening;
    public StringSetting closing;
    public ModeSetting primaryWatermarkColor;
    public ModeSetting secondaryWatermarkColor;

    public CategorySetting messageCategory;
    public ModeSetting primaryMessageColor;
    public ModeSetting secondaryMessageColor;

    public CommandsComponent(ManagerModule module) {
        super(module, "Commands", "The category containing all settings related to commands and chat messages.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        watermarkCategory = new CategorySetting("Commands Watermark", "CmdWatermark", "The category that contains all of the settings for the chat watermark.", vis);
        watermark = new BooleanSetting("CmdWatermark", "Enabled", "Whether or not to have the client's watermark show up before every chat message.", new CategorySetting.Visibility(watermarkCategory), true);
        watermarkText = new StringSetting("Commands Watermark Text", "Text", "The text that will be shown as the watermark.", new CategorySetting.Visibility(watermarkCategory), TraceWare.MOD_NAME);
        opening = new StringSetting("Commands Opening", "Opening", "The symbol that will be placed before the watermark text.", new CategorySetting.Visibility(watermarkCategory), "[");
        closing = new StringSetting("Commands Closing", "Closing", "The symbol that will be placed after the watermark text.", new CategorySetting.Visibility(watermarkCategory), "]");
        primaryWatermarkColor = new ModeSetting("Commands Primary Watermark Color", "Primary", "The primary color for the watermark.", new CategorySetting.Visibility(watermarkCategory), "Client", FormattingUtils.FORMATS);
        secondaryWatermarkColor = new ModeSetting("Commands Secondary Watermark Color", "Secondary", "The secondary color for the watermark.", new CategorySetting.Visibility(watermarkCategory), "Client", FormattingUtils.FORMATS);

        messageCategory = new CategorySetting("Commands Message", "CmdMessage", "The category that contains all of the settings for the chat messages themselves.", vis);
        primaryMessageColor = new ModeSetting("Commands Primary Message Color", "Primary", "The primary color for the message.", new CategorySetting.Visibility(messageCategory), "Client", FormattingUtils.FORMATS);
        secondaryMessageColor = new ModeSetting("Commands Secondary Message Color", "Secondary", "The secondary color for the message.", new CategorySetting.Visibility(messageCategory), "White", FormattingUtils.FORMATS);

        module.addSetting(watermarkCategory);
        module.addSetting(watermark);
        module.addSetting(watermarkText);
        module.addSetting(opening);
        module.addSetting(closing);
        module.addSetting(primaryWatermarkColor);
        module.addSetting(secondaryWatermarkColor);

        module.addSetting(messageCategory);
        module.addSetting(primaryMessageColor);
        module.addSetting(secondaryMessageColor);
    }
}