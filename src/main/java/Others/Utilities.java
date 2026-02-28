package Others;


import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.attribute.IAgeRestrictedChannel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Utilities {

    public static Utilities INSTANCE;
    public Utilities() {
        INSTANCE = this;
    }

    public Role getMostUsedRole(final Guild guild) {
        final Map<Role, Integer> map = guild.getRoles().stream()
                .collect(Collectors.toMap(Function.identity(),
                        k -> 0));
        for (final Member member : guild.getMembers()) {
            for (final Role role : member.getRoles()) {
                if (map.containsKey(role)) {
                    map.put(role, map.get(role) + 1);
                }
            }
        }
        return map.entrySet()
                .stream()
                .max(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public String capatalize(final String string) {
        return string.substring(0, 1).toUpperCase() + string.substring(1).toLowerCase();
    }

    public Color getCommonColor(final String imageUrl) {
        final BufferedImage image;
        try {
            image = ImageIO.read(new URL(imageUrl));
        } catch (IOException e) {
            throw new RuntimeException("No URL found");
        }

        final Map<Integer, Integer> colorCountMap = new HashMap<>();

        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                final int argb = image.getRGB(x, y);

                int alpha = (argb >> 24) & 0xff;

                if (alpha == 0) {
                    continue;
                }

                final int rgb = argb & 0x00FFFFFF;
                colorCountMap.put(rgb, colorCountMap.getOrDefault(rgb, 0) + 1);
            }
        }

        final int mostCommonColorRGB = colorCountMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElseThrow(() -> new RuntimeException("No color found in the image"));

        return new Color(mostCommonColorRGB);
    }


    public ArrayList<String> getAllChannelTypeCounts(final Guild guild, final boolean details) {
        final ArrayList<String> channels = new ArrayList<>();
        if (details) {
            if (!guild.getForumChannels().isEmpty()) {
                channels.add("**%s** Forum Channels".formatted(guild.getForumChannels().size()));
            }
            if (!guild.getMediaChannels().isEmpty()) {
                channels.add("**%s** Media Channels".formatted(guild.getMediaChannels().size()));
            }
            if (!guild.getNewsChannels().isEmpty()) {
                channels.add("**%s** News Channels".formatted(guild.getNewsChannels().size()));
            }
            if (!guild.getStageChannels().isEmpty()) {
                channels.add("**%s** Stage Channels".formatted(guild.getStageChannels().size()));
            }
            if (!guild.getThreadChannels().isEmpty()) {
                channels.add("**%s** Thread Channels".formatted(guild.getThreadChannels().size()));
            }
            final int size = guild.getTextChannels().stream()
                    .filter(IAgeRestrictedChannel::isNSFW)
                    .toList().size();
            if(size > 0) {
                channels.add("**%s** NSFW Channels".formatted(size));
            }
            return channels;
        }
        if (!guild.getTextChannels().isEmpty()) {
            channels.add("**%s** Text Channels".formatted(guild.getTextChannels().size()));
        }
        if (!guild.getVoiceChannels().isEmpty()) {
            channels.add("**%s** Voice Channels".formatted(guild.getVoiceChannels().size()));
        }
        if (!guild.getCategories().isEmpty()) {
            channels.add("**%s** Categories".formatted(guild.getCategories().size()));
        }
        return channels;
    }


    public ArrayList<String> getAdditonalChannels(final Guild guild) {
        final ArrayList<String> channels = new ArrayList<>();
        if (guild.getRulesChannel() != null) {
            channels.add("Rules Channel: **%s**".formatted(guild.getRulesChannel().getName()));
        }
        if (guild.getAfkChannel() != null) {
            channels.add("AFL Channel: **%s**".formatted(guild.getAfkChannel().getName()));
        }
        if (guild.getSystemChannel() != null) {
            channels.add("System Channel: **%s**".formatted(guild.getSystemChannel().getName()));
        }
        if (guild.getDefaultChannel() != null) {
            channels.add("Default Channel: **%s**".formatted(guild.getDefaultChannel().getName()));
        }
        return channels;
    }
}