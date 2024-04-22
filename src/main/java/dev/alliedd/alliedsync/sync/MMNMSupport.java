package dev.alliedd.alliedsync.sync;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.fml.ModList;

import java.sql.SQLException;


public class MMNMSupport {

    public void onPlayerJoin(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("mineminenomi")) {
    }
        }

    public void onPlayerLeave(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("mineminenomi")) {
        }
    }

    public void StoreHaki(PlayerEntity player,boolean init) throws SQLException {
    }
}
