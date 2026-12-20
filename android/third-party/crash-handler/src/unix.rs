#[cfg(not(target_os = "android"))]
mod pthread_interpose;

// Force this function to be linked, but it shouldn't actually be called by
// users directly as it interposes the libc `pthread_create`
#[doc(hidden)]
#[cfg(all(not(miri), not(target_os = "android")))]
pub use pthread_interpose::pthread_create;
