import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  globalLoading: false,
  sidebarOpen: false,
  mobileNavOpen: false,
};

const uiSlice = createSlice({
  name: 'ui',
  initialState,
  reducers: {
    setGlobalLoading(state, action) {
      state.globalLoading = action.payload;
    },
    setSidebarOpen(state, action) {
      state.sidebarOpen = action.payload;
    },
    setMobileNavOpen(state, action) {
      state.mobileNavOpen = action.payload;
    },
    toggleMobileNav(state) {
      state.mobileNavOpen = !state.mobileNavOpen;
    },
  },
});

export const { setGlobalLoading, setSidebarOpen, setMobileNavOpen, toggleMobileNav } =
  uiSlice.actions;
export default uiSlice.reducer;
