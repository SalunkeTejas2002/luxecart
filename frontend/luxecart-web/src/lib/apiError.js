/**
 * Extract a user-facing message from LuxeCart API error responses.
 */
export function getApiErrorMessage(error, fallback = 'Something went wrong') {
  const data = error?.response?.data;

  if (data?.data && typeof data.data === 'object' && !Array.isArray(data.data)) {
    const fieldMessage = Object.values(data.data).find(Boolean);
    if (fieldMessage) return String(fieldMessage);
  }

  if (data?.message) return data.message;
  if (error?.message) return error.message;
  return fallback;
}
