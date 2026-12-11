// Dynamic runtime + build-time configuration (no hardcoded localhost URLs in app code)
const runtimeBaseUrl =
  typeof window !== 'undefined' ? window.__APP_CONFIG__?.apiBaseUrl : undefined;

export const APP_CONFIG = {
  apiBaseUrl: (runtimeBaseUrl || import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/$/, ''),
  tokenStorageKey: 'inventory_auth_token',
  userStorageKey: 'inventory_auth_user',
  lastActivityStorageKey: 'inventory_last_activity_at',
  inactivityTimeoutMs: 2 * 60 * 1000,
  serviceUnavailableEvent: 'app:service-unavailable',
  endpoints: {
    auth: '/auth',
    products: '/products',
    admin: '/admin',
    publicOverview: '/public/overview',
  },
  inventoryVerticals: [
    {
      code: 'SIM_INVENTORY',
      label: 'SIM & Telecom Inventory',
      placeholderCode: 'e.g. SIM-5G-101',
      suggestedCategories: ['Prepaid SIM', 'eSIM Vouchers', 'Routers & Modems', 'Starter Kits'],
    },
    {
      code: 'SCHOOL_STOCK',
      label: 'School Stock Inventory',
      placeholderCode: 'e.g. SCH-LAB-201',
      suggestedCategories: ['Textbooks', 'Lab Equipment', 'Uniforms', 'Stationery'],
    },
    {
      code: 'BANKING_INVENTORY',
      label: 'Banking & Branch Inventory',
      placeholderCode: 'e.g. BNK-CARD-301',
      suggestedCategories: ['Payment Cards', 'Cheque Books', 'POS Terminals', 'Security Tokens'],
    },
    {
      code: 'CONSTRUCTION_INVENTORY',
      label: 'Construction Materials',
      placeholderCode: 'e.g. CON-CEM-401',
      suggestedCategories: ['Cement & Concrete', 'Steel & Rebar', 'Safety Gear', 'Power Tools'],
    },
    {
      code: 'GENERAL_RETAIL',
      label: 'General Retail & Warehouse',
      placeholderCode: 'e.g. RET-101',
      suggestedCategories: ['Peripherals', 'Displays', 'Accessories', 'Storage'],
    },
  ],
};

export function getVerticalMeta(code) {
  return (
    APP_CONFIG.inventoryVerticals.find((vertical) => vertical.code === code) ||
    APP_CONFIG.inventoryVerticals[APP_CONFIG.inventoryVerticals.length - 1]
  );
}
