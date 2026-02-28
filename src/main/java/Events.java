import Others.Utilities;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.interactions.components.buttons.ButtonStyle;

import java.time.format.DateTimeFormatter;
import java.util.Date;

public class Events extends ListenerAdapter {

    private final JDA jda;

    public Events(JDA jda) {
        this.jda = jda;
        new Utilities();
    }


    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        switch (event.getName()) {
            case "avatar" -> {
                final Member member = event.getOption("user") != null ? event.getOption("user", OptionMapping::getAsMember) : event.getMember();
                event.replyEmbeds(new EmbedBuilder()
                                .setColor(Utilities.INSTANCE.getCommonColor(member.getEffectiveAvatarUrl()))
                                .setTitle(member.getEffectiveName())
                                .setImage(member.getEffectiveAvatarUrl() + "?size=4096")
                                .setFooter("ID: %s".formatted(member.getId()))
                                .setTimestamp(new Date().toInstant())
                                .build())
                        .setEphemeral(true)
                        .queue();
            }
            case "server" -> {
                final Guild guild = event.getOption("server") != null && jda.getGuildById(event.getOption("server", OptionMapping::getAsString)) != null ? jda.getGuildById(event.getOption("server", OptionMapping::getAsString)) : event.getGuild();
                event.replyEmbeds(serverPage(guild, 1)).addActionRow(Button.success("details", "Next Page"))
                        .setEphemeral(true).queue();
            }
            case "whois" -> {
                final Member member = event.getOption("user") != null ? event.getOption("user", OptionMapping::getAsMember) : event.getMember();
                final EmbedBuilder embedBuilder = new EmbedBuilder();

                embedBuilder
                        .setColor(Utilities.INSTANCE.getCommonColor(member.getEffectiveAvatarUrl()))
                        .setTitle(member.getEffectiveName() + (member.getUser().isBot() ? " - APP" : ""))
                        .setThumbnail(member.getEffectiveAvatarUrl() + "?size=4096")
                        .addField("Guild Information","Roles | **%s**\nPermissions | **%s**"
                                .formatted(member.getRoles().size(),member.getPermissions().size()),false)
                        .addField("User information","Username: **%s**\nGlobal Name: **%s**\nStatus: **%s**"
                                .formatted(member.getUser().getName(),member.getUser().getGlobalName() != null ? member.getUser().getGlobalName() : "...",
                                        Utilities.INSTANCE.capatalize(member.getOnlineStatus().name().replace("_"," "))),false)
                        .addField("Date Information","Creation Date: **%s**\nJoin Date: **%s**\nLatest Boost Date: **%s**"
                                .formatted(member.getTimeCreated().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                                ,member.getTimeJoined().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                                ,member.getTimeBoosted() != null ? member.getTimeCreated().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) : "..."),false)
                        .setFooter("ID: %s".formatted(member.getId()))
                        .setTimestamp(new Date().toInstant());
                if(member.getUser().equals(jda.getSelfUser())) {
                    embedBuilder.addField("Sync's Information","Created by **OmarOmar93**\nTotal Joined Guilds: **%s**\nAverage Ping: **%sms**"
                            .formatted(jda.getGuilds().size(),jda.getGatewayPing()),false);
                }
                event.replyEmbeds(embedBuilder
                        .build()
                ).addActionRow(Button.success("user", "Expand Details")).setEphemeral(true).queue();
            }
        }
    }

    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {
        event.deferEdit().queue();
        switch (event.getComponentId()) {
            case "details" -> {
                final Guild guild = jda.getGuildById(event.getMessage().getEmbeds().get(0).getFooter().getText().split("ID: ")[1]);
                if (guild != null) {
                    event.getInteraction().getHook().editOriginalEmbeds(serverPage(guild, 2)).setComponents().setActionRow(Button.secondary("previous", "Main Page")).queue();
                    return;
                }
                event.editButton(event.getComponent().asDisabled().withStyle(ButtonStyle.SECONDARY).withLabel("Cannot get to the Next Page (Most Likely the bot is no longer there)")).queue();
            }
            case "previous" -> {
                final Guild guild = jda.getGuildById(event.getMessage().getEmbeds().get(0).getFooter().getText().split("ID: ")[1]);
                if (guild != null) {
                    event.getInteraction().getHook().editOriginalEmbeds(serverPage(guild, 1)).setComponents().setActionRow(Button.success("details", "Next Page")).queue();
                    return;
                }
                event.editButton(event.getComponent().asDisabled().withStyle(ButtonStyle.SECONDARY).withLabel("Cannot get to the Next Page (Most Likely the bot is no longer there)")).queue();
            }
        }
    }

    private MessageEmbed serverPage(final Guild guild, final int page) {
        switch (page) {
            case 1 -> {
                return new EmbedBuilder()
                        .setColor(Utilities.INSTANCE.getCommonColor(guild.getIconUrl()))
                        .setTitle(guild.getName())
                        .setThumbnail(guild.getIconUrl())
                        .addField("\uD83D\uDC51 Owner", guild.getOwner().getEffectiveName(), false)
                        .addField("\uD83D\uDDE8  Channels & Categories | " + guild.getChannels().size(),
                                String.join("\n", Utilities.INSTANCE.getAllChannelTypeCounts(guild, false)), false)
                        .addField("\uD83D\uDD12  Roles | " + guild.getRoles().size(), "**Highest Role:** %s\n**Lowest Role:** %s\n**Most Used Role:** %s"
                                        .formatted(guild.getRoles().get(0).getName(),
                                                guild.getRoles().get(guild.getRoles().size() - 2).getName(),
                                                Utilities.INSTANCE.getMostUsedRole(guild).getName()),
                                false)
                        .addField("<:SyncBoost:1264141820422787093> Boost Status", "**Boost Count:** %s\n**Boost Tier:** %s\n**Latest Booster:** %s"
                                .formatted(guild.getBoostCount(), Utilities.INSTANCE.capatalize(guild.getBoostTier().name().replace("_", " ")), (!guild.getBoosters().isEmpty() ? guild.getBoosters().get(0).getEffectiveName() : "None")), false)
                        .setFooter("ID: %s".formatted(guild.getId()))
                        .setTimestamp(new Date().toInstant())
                        .build();
            }
            case 2 -> {
                final EmbedBuilder embedBuilder = new EmbedBuilder();
                if (!Utilities.INSTANCE.getAllChannelTypeCounts(guild, true).isEmpty()) {
                    embedBuilder.addField("Other Channels",
                            String.join("\n", Utilities.INSTANCE.getAllChannelTypeCounts(guild, true)), false);
                }
                if (!Utilities.INSTANCE.getAdditonalChannels(guild).isEmpty()) {
                    embedBuilder.addField("Guild-Specific Channels",
                            String.join("\n", Utilities.INSTANCE.getAdditonalChannels(guild)), false);
                }
                embedBuilder
                        .setTimestamp(new Date().toInstant())
                        .setThumbnail(guild.getIconUrl())
                        .addField("Verification Level", "%s [%s]"
                                .formatted(Utilities.INSTANCE.capatalize(guild.getVerificationLevel().name())
                                        , guild.getVerificationLevel().getKey()), false)
                        .addField("Preferred Locale", "%s %s"
                                .formatted(
                                        Utilities.INSTANCE.capatalize(guild.getLocale().name().split("_")[0]),
                                        guild.getLocale().name().split("_")[1]), false)
                        .addField("Others", "MFA Level: %s\nNSFW Level: %s\nContent Filter Level: %s"
                                .formatted(Utilities.INSTANCE.capatalize(guild.getRequiredMFALevel().name()),
                                        Utilities.INSTANCE.capatalize(guild.getNSFWLevel().name()),
                                        Utilities.INSTANCE.capatalize(guild.getExplicitContentLevel().name())), false)
                        .setTitle(guild.getName() + " - Page 2")
                        .setColor(Utilities.INSTANCE.getCommonColor(guild.getIconUrl()))
                        .setFooter("ID: %s".formatted(guild.getId()));
                if (guild.getVanityUrl() != null) {
                    embedBuilder.addField("Vanity URL", guild.getVanityUrl(), false);
                }
                return embedBuilder.build();
            }
        }

        return null;
    }

}
