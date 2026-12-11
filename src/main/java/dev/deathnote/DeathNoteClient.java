//DeathNoteClient.java
package dev.deathnote;

import net.fabricmc.api.ClientModInitializer;

//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?} else {
/*import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
*///?}

public class DeathNoteClient implements ClientModInitializer {
    public static final String MOD_ID = "deathnote";
    //? if >=1.17 {
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    //?} else {
    /*public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    *///?}

    @Override
    public void onInitializeClient() {

    }
}