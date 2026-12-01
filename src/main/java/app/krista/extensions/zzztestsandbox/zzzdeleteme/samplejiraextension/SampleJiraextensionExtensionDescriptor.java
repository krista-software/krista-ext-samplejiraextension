package app.krista.extensions.zzztestsandbox.zzzdeleteme.samplejiraextension;

import app.krista.sdk.atlassian.registry.AtlassianExtensionDescriptor;

public final class SampleJiraextensionExtensionDescriptor implements AtlassianExtensionDescriptor {
    @Override
    public Class<?> getConfigClass() {
        return SampleJiraextensionExtensionConfig.class;
    }
}
