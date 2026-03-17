package net.runelite.client.plugins.cghelper;

import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import javax.inject.Inject;

@PluginDescriptor(
        name = "CG Tornado Prayer Helper",
        description = "Resources + T3 setup + tornado path + prayer countdown + audio",
        tags = {"gauntlet", "cg", "hunllef", "tornado", "prayer"}
)
public class CGHelperPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private CGHelperConfig config;
    @Inject private OverlayManager overlayManager;
    @Inject private CGHelperOverlay overlay;
    @Inject private CGHelperPanel panel;

    private int attackCount = 0;
    private int ticksUntilSwitch = 20; // 4 attacks × 5 ticks
    private Prayer currentPrayer = Prayer.PROTECT_FROM_MISSILES;

    @Override
    protected void startUp()
    {
        overlayManager.add(overlay);
        panel.start();
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        panel.stop();
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (!isInGauntlet()) return;

        ticksUntilSwitch--;
        if (ticksUntilSwitch <= 0)
        {
            switchPrayer();
            ticksUntilSwitch = 20; // reset cycle
            client.getSoundEffectManager().playSoundEffect(SoundEffect.GE_INCREMENT_PLOP); // loud switch cue
        }

        overlay.update(ticksUntilSwitch, currentPrayer);
    }

    @Subscribe
    public void onNpcSpawned(NpcSpawned event)
    {
        if (event.getNpc().getName() != null && event.getNpc().getName().contains("Tornado"))
            overlay.addTornado(event.getNpc());
    }

    @Subscribe
    public void onInventoryChanged(InventoryChanged event)
    {
        panel.updateResources(client.getInventory());
    }

    private boolean isInGauntlet()
    {
        return client.getLocalPlayer().getWorldLocation().getRegionID() == 7512; // Corrupted Gauntlet region
    }

    private void switchPrayer()
    {
        currentPrayer = (currentPrayer == Prayer.PROTECT_FROM_MISSILES)
                ? Prayer.PROTECT_FROM_MAGIC
                : Prayer.PROTECT_FROM_MISSILES;
        client.getSoundEffectManager().playSoundEffect( SoundEffect.IDLE_TICK ); // extra beep
    }
}
