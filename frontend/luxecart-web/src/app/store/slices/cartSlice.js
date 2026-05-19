import { createSlice } from '@reduxjs/toolkit';

/** Placeholder — wired to cart-service in a later phase */
const initialState = { itemCount: 0 };

const cartSlice = createSlice({
  name: 'cart',
  initialState,
  reducers: {
    setItemCount(state, action) {
      state.itemCount = action.payload;
    },
  },
});

export const { setItemCount } = cartSlice.actions;
export default cartSlice.reducer;
