export function extractErrorMessage(err: any,
                                    fallback = 'An error occurred.'
                                   ): string {
  if (!err) return fallback;

  // Network error — backend not running
  if (err.status === 0)
    return 'Cannot reach the server. Is it running?';

  // Unauthorized — bad credentials
  if (err.status === 401)
    return err.error?.message || 'Invalid credentials.';

  // Forbidden
  if (err.status === 403)
    return 'You do not have permission to perform this action.';

  // Not found
  if (err.status === 404)
    return err.error?.message || 'Resource not found.';

  // Validation errors from @Valid
  if (err.status === 400 && err.error) {
    if (err.error.message) return err.error.message;
    if (typeof err.error === 'object') {
      const first = Object.values(err.error)[0];
      if (typeof first === 'string') return first;
    }
  }

  // Server error — show backend message if available
  if (err.status === 500)
    return err.error?.message || 'Server error. Please try again.';

  return err.error?.message || fallback;
}