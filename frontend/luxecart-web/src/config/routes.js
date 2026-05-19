export const ROUTES = {
  home: '/',
  login: '/login',
  register: '/register',
  products: '/products',
  productDetail: (slugOrId = ':slugOrId') => `/products/${slugOrId}`,
  cart: '/cart',
  checkout: '/checkout',
  wishlist: '/wishlist',
  orders: '/orders',
  profile: '/profile',
  admin: {
    root: '/admin',
    dashboard: '/admin/dashboard',
    products: '/admin/products',
    orders: '/admin/orders',
  },
  notFound: '*',
};
