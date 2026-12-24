import type { Meta, StoryObj } from '@storybook/web-components';
import { html } from 'lit';
import { events, voice } from './index.js';

const meta: Meta = { title: 'Hyle/Current controls', parameters: { layout: 'padded', backgrounds: { default: 'near' } } };
export default meta;
type Story = StoryObj;

export const Cells: Story = {
  render: () => html`<div style="display:grid;gap:28px;justify-items:start">
    <hy-cells><button data-act="send" data-form="primary">Publish</button></hy-cells>
    <hy-cells><button data-act="copy">Duplicate</button></hy-cells>
    <hy-cells><button data-act="join">Merge</button></hy-cells>
    <hy-cells><button data-act="keep">Save</button></hy-cells>
    <hy-cells><button data-act="back">Undo</button></hy-cells>
    <hy-cells><button data-form="more" data-menu="Copy link,Message,Mail">Share</button></hy-cells>
    <hy-cells><button data-act="reduce" data-where="local">Summarise</button></hy-cells>
    <hy-cells><button data-act="find" data-where="cloud">Search</button></hy-cells>
    <hy-cells><button data-act="remove" data-form="open">Delete</button></hy-cells>
    <hy-cells><button data-form="dormant">Export</button></hy-cells>
    <hy-cells choice="one" label="Range"><button>Day</button><button aria-checked="true">Week</button><button>Month</button></hy-cells>
    <hy-cells choice="one" shape="square" label="State"><button aria-checked="true">At rest</button><button data-where="local">Working here</button><button>Whole</button></hy-cells>
  </div>`,
};
export const Fields: Story = {
  render: () => html`<div style="display:grid;gap:14px;max-width:420px">
    <hy-capsule hint="Letters only"><input required pattern="[A-Za-z ]+" placeholder="Name" aria-label="Name" /></hy-capsule>
    <hy-select label="Title" options="Mr.,Mrs.,Dr.,Miss" required></hy-select>
    <hy-capsule><input disabled placeholder="Not editable" aria-label="Locked" /></hy-capsule>
    <hy-switch on>Keep on this device</hy-switch>
    <hy-switch loss>Back up tonight</hy-switch>
  </div>`,
};
export const Voice: Story = {
  render: () => html`<div style="display:flex;flex-wrap:wrap;gap:12px">
    ${Object.entries(events).map(([id, e]) => html`<hy-cells mute><button @click=${() => voice(id, { force: true })}>${e.name}</button></hy-cells>`)}
  </div>`,
};
export const Theme: Story = { render: () => html`<hy-theme></hy-theme>` };
