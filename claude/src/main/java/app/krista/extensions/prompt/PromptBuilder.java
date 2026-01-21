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

package app.krista.extensions.prompt;

public class PromptBuilder {

    private static final String BASE_PROMPT = "Context: Here is a question/json schema for a given document. " +
            "            \"Instructions: Below is a question/json schema that contains the information we want to read from the document. In case of json schema try to give output by filling up json\n" +
            "               <question>%s</question>" +
            "            \"Answer:";

    public static String get(String jsonSchema) {
        return String.format(BASE_PROMPT, jsonSchema);
    }

}
