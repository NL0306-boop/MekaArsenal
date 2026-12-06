package dev.nl0306.mekaarsenal;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(MekaArsenal.MODID)
public class MekaArsenal {
    public static final String MODID = "mekaarsenal";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MekaArsenal() {
        LOGGER.info("MekaArsenal initializing");
    }
}
