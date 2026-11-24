/*
 * Claude Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package app.krista.extensions.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the plain data models: {@link ServiceConfig}, {@link ServiceMap} and
 * {@link ServiceType}.
 */
class ServiceModelTest {

    @Test
    @DisplayName("ServiceConfig exposes its callback URL and type")
    void serviceConfig_accessors() {
        ServiceConfig config = new ServiceConfig("https://callback", ServiceType.DEFAULT);
        assertEquals("https://callback", config.getCallbackUrl());
        assertEquals(ServiceType.DEFAULT, config.getModelType());
    }

    @Test
    @DisplayName("ServiceConfig equality is based on callback URL and type")
    void serviceConfig_equalsAndHashCode() {
        ServiceConfig a = new ServiceConfig("https://cb", ServiceType.DEFAULT);
        ServiceConfig b = new ServiceConfig("https://cb", ServiceType.DEFAULT);
        ServiceConfig differentType = new ServiceConfig("https://cb", ServiceType.FALLBACK);
        ServiceConfig differentUrl = new ServiceConfig("https://other", ServiceType.DEFAULT);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(a, a);
        assertNotEquals(a, differentType);
        assertNotEquals(a, differentUrl);
        assertNotEquals(a, null);
        assertNotEquals(a, "not a config");
    }

    @Test
    @DisplayName("ServiceConfig toString includes the callback URL and type")
    void serviceConfig_toString() {
        String text = new ServiceConfig("https://cb", ServiceType.FALLBACK).toString();
        assertTrue(text.contains("https://cb"));
        assertTrue(text.contains("FALLBACK"));
    }

    @Test
    @DisplayName("ServiceMap adds and removes connections, de-duplicating identical entries")
    void serviceMap_addRemove() {
        ServiceMap map = new ServiceMap();
        assertTrue(map.getConnections().isEmpty());

        map.addConnection("https://cb", ServiceType.DEFAULT);
        map.addConnection("https://cb", ServiceType.DEFAULT); // duplicate — set de-dupes
        assertEquals(1, map.getConnections().size());

        map.addConnection("https://cb2", ServiceType.FALLBACK);
        assertEquals(2, map.getConnections().size());

        map.removeConnection("https://cb", ServiceType.DEFAULT);
        Set<ServiceConfig> remaining = map.getConnections();
        assertEquals(1, remaining.size());
        assertTrue(remaining.contains(new ServiceConfig("https://cb2", ServiceType.FALLBACK)));
    }

    @Test
    @DisplayName("ServiceType exposes the expected enum constants")
    void serviceType_values() {
        assertEquals(2, ServiceType.values().length);
        assertEquals(ServiceType.DEFAULT, ServiceType.valueOf("DEFAULT"));
        assertEquals(ServiceType.FALLBACK, ServiceType.valueOf("FALLBACK"));
    }
}
