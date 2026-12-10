use std::fmt::Display;

#[derive(Debug, Default, Copy, Clone, PartialEq, Eq, Hash)]
pub struct Coord {
    pub x: i64,
    pub y: i64,
}

impl Coord {
    pub fn new(x: i64, y: i64) -> Self {
        Self { x, y }
    }

    pub fn north(&self) -> Self {
        Self::new(self.x, self.y - 1)
    }

    pub fn south(&self) -> Self {
        Self::new(self.x, self.y + 1)
    }

    pub fn east(&self) -> Self {
        Self::new(self.x + 1, self.y)
    }

    pub fn west(&self) -> Self {
        Self::new(self.x - 1, self.y)
    }

    pub fn zero() -> Self {
        Self::new(0, 0)
    }

    pub fn translate(&self, amount: Self) -> Self {
        Self::new(self.x + amount.x, self.y + amount.y)
    }
}

impl From<(i64, i64)> for Coord {
    fn from(value: (i64, i64)) -> Self {
        let (x, y) = value;
        Self { x, y }
    }
}

impl Display for Coord {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        write!(f, "({}, {})", self.x, self.y)
    }
}
