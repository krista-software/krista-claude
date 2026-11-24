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

package app.krista.extensions;

import app.krista.extension.util.InvokerAttributeProvider;
import app.krista.extensions.util.Constants;
import app.krista.extensions.util.ModelResolver;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import javax.inject.Named;

@Service
public class Attributes {

    @Inject
    @Named(Constants.API_KEY)
    private InvokerAttributeProvider<String> license;

    @Inject
    @Named(Constants.MODEL)
    private InvokerAttributeProvider<String> model;

    public String getLicense(){
        return license.get();
    }

    /**
     * Returns the Anthropic API model ID for the model selected in the "Model" dropdown,
     * falling back to the default model when nothing is selected (e.g. a connection
     * configured before the dropdown existed).
     */
    public String getModel(){
        return ModelResolver.resolveApiModelId(model != null ? model.get() : null);
    }

    /**
     * Returns the user-friendly display name of the selected model (e.g. "Claude Sonnet 4.6").
     */
    public String getModelDisplayName(){
        return ModelResolver.getDisplayName(model != null ? model.get() : null);
    }

}
