use std::ops::{Add, Sub};

use crate::numerics::{One, Zero};

pub trait Coord<T> {
    fn x(&self) -> &T;
    fn y(&self) -> &T;
    fn zero() -> Self;
    fn north(&self) -> Self;
    fn south(&self) -> Self;
    fn east(&self) -> Self;
    fn west(&self) -> Self;
    fn translate(&self, amount: Self) -> Self;
}

impl<T> Coord<T> for (T, T)
where
    T: Add<Output = T> + Sub<Output = T> + One + Zero + Copy,
{
    fn x(&self) -> &T {
        &self.0
    }

    fn y(&self) -> &T {
        &self.1
    }

    fn north(&self) -> Self {
        (self.0, self.1 - T::one())
    }

    fn south(&self) -> Self {
        (self.0, self.1 + T::one())
    }

    fn east(&self) -> Self {
        (self.0 + T::one(), self.1)
    }

    fn west(&self) -> Self {
        (self.0 - T::one(), self.1)
    }

    fn zero() -> Self {
        (T::zero(), T::zero())
    }

    fn translate(&self, amount: Self) -> Self {
        (self.0 + amount.0, self.1 + amount.1)
    }
}
