import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/login/src/vaadin-login-form.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/buttonFunctions.js';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/notification/src/vaadin-notification.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import 'Frontend/generated/jar-resources/vaadin-grid-flow-selection-column.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import '@vaadin/confirm-dialog/src/vaadin-confirm-dialog.js';
import '@vaadin/integer-field/src/vaadin-integer-field.js';
import '@vaadin/email-field/src/vaadin-email-field.js';
import '@vaadin/icon/src/vaadin-icon.js';
import '@vaadin/upload/src/vaadin-upload.js';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/contextMenuConnector.js';
import 'Frontend/generated/jar-resources/contextMenuTargetConnector.js';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/gridConnector.ts';
import '@vaadin/icons/vaadin-iconset.js';
import '@vaadin/text-area/src/vaadin-text-area.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import '@vaadin/vaadin-lumo-styles/color-global.js';
import '@vaadin/vaadin-lumo-styles/typography-global.js';
import '@vaadin/vaadin-lumo-styles/sizing.js';
import '@vaadin/vaadin-lumo-styles/spacing.js';
import '@vaadin/vaadin-lumo-styles/style.js';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'c8e1a7f04cf5480fa819118f57e27c92591237a07d3622b3a410cbc42bf16d50') {
    pending.push(import('./chunks/chunk-21b8e0a616a14f5cb77b65606dc6c4e0b5069ad3b8ba09264b297e616fd57c9f.js'));
  }
  if (key === 'b1afd9282eda9868def7180a2a9055002c401ca6b67303299545107b9b4bda7f') {
    pending.push(import('./chunks/chunk-d96e6961349b0e30d3975d374071d4293dd68947f6b2f8258c10a5bb12f5e23d.js'));
  }
  if (key === '1496926a678d0e02679e10c96f7bb2411de622f19e19d288798a93731e65a232') {
    pending.push(import('./chunks/chunk-d96e6961349b0e30d3975d374071d4293dd68947f6b2f8258c10a5bb12f5e23d.js'));
  }
  if (key === '88219f9032c49ce5c8a48de2aaa7aae687ba7208be3025a44fbc6a8a4eb3a242') {
    pending.push(import('./chunks/chunk-4d4b57885b5f51a8906be74d09e4f7183da61cfdc27430918d9ed6056d515957.js'));
  }
  if (key === 'eceadd53ccac2ae5c992f334483cbe1d5d77eca7a512b7eab56e8d7b9ebb37c6') {
    pending.push(import('./chunks/chunk-d96e6961349b0e30d3975d374071d4293dd68947f6b2f8258c10a5bb12f5e23d.js'));
  }
  return Promise.all(pending);
}

window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}