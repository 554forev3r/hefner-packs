package hefnerpacks;

import net.fabricmc.api.ClientModInitializer;

public class HefnerPacksMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HefnerConfig.load();
    }
}
