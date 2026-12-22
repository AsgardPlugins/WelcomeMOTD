package com.github.asgard.welcomemotd.utils;

import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.github.asgard.welcomemotd.config.ConfigManager;
import com.github.asgard.welcomemotd.config.ConfigManager.Motd;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessagesTest {
    @TempDir Path directory;

    private ConfigManager load(String yaml) throws Exception {
        var file = Files.writeString(directory.resolve("config.yml"), yaml);
        var config = ConfigManager.load(file.toFile());
        assertEquals(yaml, Files.readString(file));
        return config;
    }

    @Test
    void simpleConfigStaysIntact() throws Exception {
        var config = load("enabled: false\nmotd: [one, two]\nsettings: {delay: '20'}");
        assertFalse(config.enabled());
        assertEquals(20, config.delay());
        assertEquals(List.of(new Motd("motd", "", List.of("one", "two"))), config.motds());
    }

    @Test
    void keepsOrderAndPermissions() throws Exception {
        var config = load("""
                motds:
                  staff:
                    permission: staff.motd
                    message: hello
                  1:
                    message: [one, two]
                """);
        assertEquals(List.of(new Motd("staff", "staff.motd", List.of("hello")),
                new Motd("1", "", List.of("one", "two"))), config.motds());
    }

    @Test
    void rejectsMalformedEntries() {
        assertThrows(InvalidConfigurationException.class, () -> load("settings: {enabled: flase}"));
        assertThrows(InvalidConfigurationException.class, () -> load("motds: {staff: broken}"));
        assertThrows(InvalidConfigurationException.class, () -> load("motds: {staff: {message: []}}"));
        assertThrows(InvalidConfigurationException.class, () -> load("motds: {staff: {permission: [x], message: hi}}"));
    }

    @Test
    void translatesLegacyColorsAlongsideMiniMessage() {
        assertEquals("<red>Hello<reset> <#abcdef><player>", MessageUtils.convertLegacyColors("&CHello§r &#abcdef<player>"));
    }
}
