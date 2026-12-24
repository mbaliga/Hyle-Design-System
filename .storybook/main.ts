import type { StorybookConfig } from '@storybook/web-components-vite';

const config: StorybookConfig = {
  stories: ['../stories/**/*.mdx', '../stories/**/*.stories.@(js|ts)', '../src/**/*.stories.@(js|ts)'],
  addons: ['@storybook/addon-essentials'],
  staticDirs: ['../public'],
  framework: {
    name: '@storybook/web-components-vite',
    options: {},
  },
  // staticDirs already copies public/. Vite would copy it too, at the same moment, and the two
  // sometimes collide ("EEXIST: mkdir storybook-static/hyle").
  viteFinal: (config, { configType }) => (configType === 'PRODUCTION' ? { ...config, publicDir: false } : config),
  core: {
    disableTelemetry: true,
  },
};

export default config;
