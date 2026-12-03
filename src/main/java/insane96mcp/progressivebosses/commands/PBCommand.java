package insane96mcp.progressivebosses.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.module.wither.ai.WitherChargeAttackGoal;
import insane96mcp.progressivebosses.module.wither.entity.PBWither;
import insane96mcp.progressivebosses.module.wither.entity.minion.WitherMinion;
import insane96mcp.progressivebosses.setup.PBEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import javax.annotation.Nullable;

public class PBCommand {

    private PBCommand() {

    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("pb").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("summon")
                        .then(Commands.literal("wither")
                                .then(Commands.argument("lvl", IntegerArgumentType.integer())
                                        .then(Commands.argument("pos", Vec3Argument.vec3())
                                                .executes(context -> summonWither(context.getSource(), IntegerArgumentType.getInteger(context, "lvl"), Vec3Argument.getVec3(context, "pos"))))
                                        .executes(context -> summonWither(context.getSource(), IntegerArgumentType.getInteger(context, "lvl"), context.getSource().getPosition()))))
                        .then(Commands.literal("wither_minion")
                                .then(Commands.argument("lvl", IntegerArgumentType.integer())
                                        .then(Commands.argument("pos", Vec3Argument.vec3())
                                                .executes(context -> summonWitherMinion(context.getSource(), IntegerArgumentType.getInteger(context, "lvl"), Vec3Argument.getVec3(context, "pos"))))
                                        .executes(context -> summonWitherMinion(context.getSource(), IntegerArgumentType.getInteger(context, "lvl"), context.getSource().getPosition())))))
                .then(Commands.literal("set")
                        .then(Commands.literal("wither")
                                .then(Commands.argument("targets", EntityArgument.entities())
                                        .then(Commands.literal("charging")
                                                .executes(context -> witherCharge(context.getSource(), EntityArgument.getEntities(context, "targets"))))
                                        .then(Commands.literal("barraging")
                                                .executes(context -> witherBarrage(context.getSource(), EntityArgument.getEntities(context, "targets"))))))));
        /*dispatcher.register(Commands.literal("progressivebosses").requires(source -> source.hasPermission(2))
            .then(Commands.literal("lvl")
                .then(Commands.argument("targetPlayer", EntityArgument.player())
                    .then(Commands.literal("get")
                        .then(Commands.literal("dragon")
                            .executes(context -> getBossDifficulty(context.getSource(), EntityArgument.getPlayer(context, "targetPlayer"), "dragon"))
                        )
                        .executes(context -> getBossDifficulty(context.getSource(), EntityArgument.getPlayer(context, "targetPlayer"), ""))
                    )
                    .then(Commands.literal("set")
                        .then(Commands.literal("dragon")
                            .then(Commands.argument("amount", IntegerArgumentType.integer(0, insane96mcp.progressivebosses.module.dragon.feature.DifficultyFeature.maxDifficulty))
                                .executes(context -> setBossDifficulty(context.getSource(), EntityArgument.getPlayer(context, "targetPlayer"), "dragon", IntegerArgumentType.getInteger(context, "amount")))
                            )
                        )
                    )
                    .then(Commands.literal("add")
                        .then(Commands.literal("dragon")
                            .then(Commands.argument("amount", IntegerArgumentType.integer(0, insane96mcp.progressivebosses.module.dragon.feature.DifficultyFeature.maxDifficulty))
                                .executes(context -> addBossDifficulty(context.getSource(), EntityArgument.getPlayer(context, "targetPlayer"),"dragon", IntegerArgumentType.getInteger(context, "amount")))
                            )
                        )
                    )
                )
            )
            .then(Commands.literal("summon")
                .then(Commands.literal(Strings.Tags.WITHER_MINION)
                    .then(Commands.argument("difficulty", IntegerArgumentType.integer(0))
                        .executes(context -> summon(context.getSource(), Strings.Tags.WITHER_MINION, IntegerArgumentType.getInteger(context, "lvl"), context.getArgument("isPowered", Boolean.class)))
                    )
                )
                .then(Commands.literal(Strings.Tags.DRAGON_MINION)
                    .then(Commands.argument("difficulty", IntegerArgumentType.integer(0, insane96mcp.progressivebosses.module.dragon.feature.DifficultyFeature.maxDifficulty))
                        .executes(context -> summon(context.getSource(), Strings.Tags.DRAGON_MINION, IntegerArgumentType.getInteger(context, "lvl"), false))
                    )
                )
            )
        );*/
    }

    private static int summonWither(CommandSourceStack source, int lvl, Vec3 pos) {
        PBWither wither = PBEntities.WITHER.get().create(source.getLevel(), EntitySpawnReason.COMMAND);
        if (wither != null) {
            wither.setLvl(lvl);
            wither.setHealth(wither.getMaxHealth());
            wither.setPos(pos);
            if (!source.getLevel().addFreshEntity(wither))
                wither = null;
        }
        return sendSummonResult(source, PBEntities.WITHER.get(), wither, lvl);
    }

    private static int summonWitherMinion(CommandSourceStack source, int lvl, Vec3 pos) {
        return sendSummonResult(source, PBEntities.WITHER_MINION.get(), WitherMinion.create(source.getLevel(), pos, null, lvl, false), lvl);
    }

    private static int sendSummonResult(CommandSourceStack source, EntityType<?> entityType, @Nullable Entity entity, int lvl) {
        if (entity == null) {
            source.sendFailure(Component.translatable(ProgressiveBosses.lang("command.failed_to_summon"), entityType.getDescription()));
            return 0;
        }
        Component name = entity.getDisplayName();
        source.sendSuccess(() -> Component.translatable(ProgressiveBosses.lang("command.summoned_entity"), name, lvl), true);
        return 1;
    }

    private static int witherCharge(CommandSourceStack source, Collection<? extends Entity> pTargets) {
        int setToCharge = 0;
        for (Entity target : pTargets) {
            if (target instanceof PBWither pbWither) {
                if (pbWither.initCharging(WitherChargeAttackGoal.ChargeType.ON_HIT))
                    setToCharge++;
            }
        }
        return setToCharge;
    }

    private static int witherBarrage(CommandSourceStack source, Collection<? extends Entity> pTargets) {
        int setToBarrage = 0;
        for (Entity target : pTargets) {
            if (target instanceof PBWither pbWither) {
                if (pbWither.initBarrageChargeUp())
                    setToBarrage++;
            }
        }
        return setToBarrage;
    }
}
