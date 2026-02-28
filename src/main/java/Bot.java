import Others.DataHandler;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.requests.restaction.CommandListUpdateAction;


import java.util.EnumSet;


public class Bot {

    public static JDA jda;

    public static void main(String[] args) {
        jda = JDABuilder
                .create("TOKEN", EnumSet.of(GatewayIntent.GUILD_PRESENCES, GatewayIntent.GUILD_EMOJIS_AND_STICKERS, GatewayIntent.GUILD_MEMBERS))
                .build();
        jda.addEventListener(new Events(jda));
        reloadCommands();
        new DataHandler();
    }

    private static void reloadCommands() {
        final CommandListUpdateAction commands = jda.updateCommands();
        commands.addCommands(
                Commands.slash("avatar", "Get User's Avatar")
                        .addOption(OptionType.USER, "user", "A Discord User", false),
                Commands.slash("server", "Get Server's information")
                        .setGuildOnly(true)
                        .addOption(OptionType.STRING, "server", "A Discord Guild", false),
                Commands.slash("whois", "Get User's Information")
                        .addOption(OptionType.USER, "user", "A Discord User", false)

        );
        commands.queue();
    }

}
