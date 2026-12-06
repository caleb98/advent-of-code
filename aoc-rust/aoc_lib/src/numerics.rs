pub trait One {
    fn one() -> Self;
}

pub trait Zero {
    fn zero() -> Self;
}

pub trait Integer {}
pub trait Float {}

macro_rules! impl_one_and_zero {
    ($ty:ident, $one:expr, $zero:expr) => {
        impl One for $ty {
            fn one() -> Self {
                $one
            }
        }

        impl Zero for $ty {
            fn zero() -> Self {
                $zero
            }
        }
    };
}

macro_rules! impl_int {
    ($ty:ident) => {
        impl_one_and_zero!($ty, 1, 0);

        impl Integer for $ty {}
    };
}

macro_rules! impl_float {
    ($ty:ident) => {
        impl_one_and_zero!($ty, 1.0, 0.0);

        impl Float for $ty {}
    };
}

impl_int!(u8);
impl_int!(u16);
impl_int!(u32);
impl_int!(u64);
impl_int!(i8);
impl_int!(i16);
impl_int!(i32);
impl_int!(i64);

impl_float!(f32);
impl_float!(f64);
