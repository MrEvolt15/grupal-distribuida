import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/buttonFunctions.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import '@vaadin/vaadin-lumo-styles/color-global.js';
import '@vaadin/vaadin-lumo-styles/typography-global.js';
import '@vaadin/vaadin-lumo-styles/sizing.js';
import '@vaadin/vaadin-lumo-styles/spacing.js';
import '@vaadin/vaadin-lumo-styles/style.js';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'c18e020ecf44c626eb1a7781aa3724d810d9f1b6916446637657168ad072cc41') {
    pending.push(import('./chunks/chunk-d586acefc785c7ea140bf375b6fc0be68de8aadf775f2dd1b85318d3447b9da5.js'));
  }
  if (key === 'a58edd666064d11be9e21227a8fa0902b202db91c9862e42fda90fbd4506991d') {
    pending.push(import('./chunks/chunk-79e886b2ec5f9f668ce229233888a0e682e10e572c4d86755c579524ae476af1.js'));
  }
  return Promise.all(pending);
}

window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;