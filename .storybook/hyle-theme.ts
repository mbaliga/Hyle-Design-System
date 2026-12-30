import { create } from '@storybook/theming';

/** Hyle Storybook theme — inky, monumental, Archivo. */
export default create({
  base: 'dark',
  brandTitle: 'Hyle — matter behaving',
  brandUrl: 'https://github.com/mbaliga/Hyle-Design-System',

  colorPrimary: '#8e7bff',
  colorSecondary: '#8e7bff',

  appBg: '#07070a',
  appContentBg: '#07070a',
  appPreviewBg: '#000000',
  appBorderColor: 'rgba(255,255,255,0.08)',
  appBorderRadius: 10,

  textColor: '#ece8e4',
  textInverseColor: '#07070a',
  textMutedColor: 'rgba(236,232,228,0.68)',

  barTextColor: 'rgba(236,232,228,0.68)',
  barSelectedColor: '#8e7bff',
  barHoverColor: '#8e7bff',
  barBg: '#07070a',

  inputBg: '#16161a',
  inputBorder: 'rgba(255,255,255,0.14)',
  inputTextColor: '#ece8e4',
  inputBorderRadius: 8,

  fontBase: "'Archivo Variable', ui-sans-serif, system-ui, sans-serif",
  fontCode: "'JetBrains Mono Variable', ui-monospace, monospace",
});
