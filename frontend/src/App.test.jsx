import { act, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { AppRoutes } from './App';
import { APP_CONFIG } from './config/config';
import { AuthProvider } from './context/AuthContext';
import { adminService } from './services/adminService';
import { inventoryService } from './services/inventoryService';
import { publicService } from './services/publicService';

vi.mock('./services/publicService', () => ({
  publicService: { getOverview: vi.fn() },
}));

vi.mock('./services/inventoryService', () => ({
  inventoryService: {
    listProducts: vi.fn(),
    getSummary: vi.fn(),
    getCategories: vi.fn(),
    getMovements: vi.fn(),
    createProduct: vi.fn(),
    updateProduct: vi.fn(),
    restockProduct: vi.fn(),
    sellProduct: vi.fn(),
    deleteProduct: vi.fn(),
  },
}));

vi.mock('./services/adminService', () => ({
  adminService: {
    getGlobalSummary: vi.fn(),
    listAllUsers: vi.fn(),
    listAllProducts: vi.fn(),
    listAllMovements: vi.fn(),
  },
}));

describe('Multi-vertical role-based App', () => {
  afterEach(() => {
    vi.useRealTimers();
  });

  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
    publicService.getOverview.mockResolvedValue({
      totalOrganizations: 4,
      totalProducts: 8,
      totalUnits: 480,
      verticals: [
        {
          code: 'SIM_INVENTORY',
          displayName: 'SIM & Telecom Inventory',
          description: 'Track SIM packs and routers.',
          suggestedCategories: ['Prepaid SIM'],
          productCount: 2,
        },
      ],
      featuredProducts: [],
    });
  });

  it('renders the public showcase page at / when logged out', async () => {
    render(
      <MemoryRouter initialEntries={['/']}>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(await screen.findByText('SIM & Telecom Inventory')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Create Free Workspace/i })).toBeInTheDocument();
    expect(screen.getByText(/Sri Hruday Preetham Perika/i)).toBeInTheDocument();
  });

  it('renders customer dashboard and sells stock when logged in as CUSTOMER', async () => {
    const user = userEvent.setup();
    localStorage.setItem(APP_CONFIG.tokenStorageKey, 'fake-jwt-token');
    localStorage.setItem(
      APP_CONFIG.userStorageKey,
      JSON.stringify({
        id: 2,
        fullName: 'Riya Telecom',
        email: 'sim@telecomhub.local',
        organizationName: 'TelecomHub',
        role: 'CUSTOMER',
        inventoryType: 'SIM_INVENTORY',
      })
    );

    inventoryService.listProducts.mockResolvedValue([
      {
        productCode: 'SIM-5G-101',
        name: '5G Prepaid SIM Pack',
        category: 'Prepaid SIM',
        unitPrice: 99,
        quantity: 120,
        reorderLevel: 25,
        stockValue: 11880,
        lowStock: false,
      },
    ]);
    inventoryService.getSummary.mockResolvedValue({
      totalProducts: 1,
      totalUnits: 120,
      totalStockValue: 11880,
      lowStockCount: 0,
      outOfStockCount: 0,
    });
    inventoryService.getCategories.mockResolvedValue(['Prepaid SIM']);
    inventoryService.getMovements.mockResolvedValue([]);
    inventoryService.sellProduct.mockResolvedValue({});

    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(await screen.findByText('5G Prepaid SIM Pack')).toBeInTheDocument();
    expect(screen.getByText('TelecomHub Workspace')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Sell 5G Prepaid SIM Pack' }));
    await user.click(screen.getByRole('button', { name: 'Confirm Sale' }));

    await waitFor(() => {
      expect(inventoryService.sellProduct).toHaveBeenCalledWith('SIM-5G-101', 1, '');
    });
  });

  it('allows ADMIN to view all customer products on /admin', async () => {
    localStorage.setItem(APP_CONFIG.tokenStorageKey, 'admin-jwt-token');
    localStorage.setItem(
      APP_CONFIG.userStorageKey,
      JSON.stringify({
        id: 1,
        fullName: 'Platform Admin',
        email: 'admin@inventory.local',
        organizationName: 'HQ',
        role: 'ADMIN',
        inventoryType: 'GENERAL_RETAIL',
      })
    );

    adminService.getGlobalSummary.mockResolvedValue({
      totalProducts: 1,
      totalUnits: 18,
      totalStockValue: 33300,
      lowStockCount: 0,
      outOfStockCount: 0,
    });
    adminService.listAllUsers.mockResolvedValue([
      {
        id: 3,
        fullName: 'Arjun',
        organizationName: 'Oakridge Academy',
        role: 'CUSTOMER',
        inventoryTypeLabel: 'School Stock Inventory',
      },
    ]);
    adminService.listAllProducts.mockResolvedValue([
      {
        productCode: 'SCH-LAB-201',
        name: 'Physics Lab Kit',
        category: 'Lab Equipment',
        ownerEmail: 'school@oakridge.local',
        organizationName: 'Oakridge Academy',
        inventoryTypeLabel: 'School Stock Inventory',
        unitPrice: 1850,
        quantity: 18,
        reorderLevel: 5,
        stockValue: 33300,
        lowStock: false,
      },
    ]);
    adminService.listAllMovements.mockResolvedValue([]);

    render(
      <MemoryRouter initialEntries={['/admin']}>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(await screen.findByText('Physics Lab Kit')).toBeInTheDocument();
    expect(screen.getByText('Oakridge Academy')).toBeInTheDocument();
  });

  it('auto-logouts after 2 minutes of inactivity', async () => {
    vi.useFakeTimers();
    localStorage.setItem(APP_CONFIG.tokenStorageKey, 'fake-jwt-token');
    localStorage.setItem(
      APP_CONFIG.userStorageKey,
      JSON.stringify({
        id: 2,
        fullName: 'Riya Telecom',
        email: 'sim@telecomhub.local',
        organizationName: 'TelecomHub',
        role: 'CUSTOMER',
        inventoryType: 'SIM_INVENTORY',
      })
    );
    inventoryService.listProducts.mockResolvedValue([]);
    inventoryService.getSummary.mockResolvedValue({
      totalProducts: 0,
      totalUnits: 0,
      totalStockValue: 0,
      lowStockCount: 0,
      outOfStockCount: 0,
    });
    inventoryService.getCategories.mockResolvedValue([]);
    inventoryService.getMovements.mockResolvedValue([]);

    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    );

    await act(async () => {
      await Promise.resolve();
    });
    expect(screen.getByText('TelecomHub Workspace')).toBeInTheDocument();

    await act(async () => {
      vi.advanceTimersByTime(APP_CONFIG.inactivityTimeoutMs);
    });

    expect(localStorage.getItem(APP_CONFIG.tokenStorageKey)).toBeNull();
    expect(screen.getByText('Signed out automatically after 2 minutes of inactivity.')).toBeInTheDocument();
  });

  it('shows MaintenancePage when backend service is unavailable and recovers on retry', async () => {
    const user = userEvent.setup();
    render(
      <MemoryRouter initialEntries={['/']}>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(await screen.findByText('SIM & Telecom Inventory')).toBeInTheDocument();

    act(() => {
      window.dispatchEvent(new CustomEvent(APP_CONFIG.serviceUnavailableEvent));
    });

    expect(screen.getByText('Currently Under Maintenance')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Retry Connection' }));

    expect(await screen.findByText('SIM & Telecom Inventory')).toBeInTheDocument();
  });
});
