use std::{collections::HashMap, fmt::Display, ops::Range};

use crate::coord::Coord;

pub struct NoDefault;
pub struct WithDefault<T>(T);

#[derive(Debug, Clone)]
pub struct Grid<T, D = NoDefault> {
    default: D,
    entries: HashMap<Coord, T>,
    x_min: Option<i64>,
    y_min: Option<i64>,
    x_max: Option<i64>,
    y_max: Option<i64>,
}

impl<T> Grid<T, NoDefault>
where
    T: Copy,
{
    pub fn new() -> Self {
        Self {
            default: NoDefault,
            entries: HashMap::new(),
            x_min: None,
            y_min: None,
            x_max: None,
            y_max: None,
        }
    }

    pub fn get(&self, coord: &Coord) -> Option<T> {
        self.entries.get(coord).copied()
    }

    pub fn get_nesw(&self, center: &Coord) -> [Option<T>; 4] {
        [
            self.get(&center.north()),
            self.get(&center.east()),
            self.get(&center.south()),
            self.get(&center.west()),
        ]
    }
}

impl<T> Default for Grid<T, NoDefault>
where
    T: Copy,
{
    fn default() -> Self {
        Self::new()
    }
}

impl Grid<char, NoDefault> {
    pub fn from_input(input: &str) -> Self {
        let mut grid = Self::new();
        for (row, line) in input.trim().lines().enumerate() {
            for (col, c) in line.chars().enumerate() {
                let x = col as i64;
                let y = row as i64;
                grid.insert(Coord::new(x, y), c);
            }
        }
        grid
    }
}

impl Display for Grid<char, NoDefault> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        if self.entries.is_empty() {
            return write!(f, "<empty grid>");
        }

        let mut x_min = i64::MAX;
        let mut x_max = i64::MIN;
        let mut y_min = i64::MAX;
        let mut y_max = i64::MIN;

        for &Coord { x, y } in self.entries.keys() {
            x_min = x_min.min(x);
            x_max = x_max.max(x);
            y_min = y_min.min(y);
            y_max = y_max.max(y);
        }

        for y in y_min..=y_max {
            for x in x_min..=x_max {
                write!(f, "{}", self.get(&Coord::new(x, y)).unwrap_or(' '))?;
            }
            writeln!(f)?;
        }

        Ok(())
    }
}

impl<T> Grid<T, WithDefault<T>>
where
    T: Copy,
{
    pub fn new(default: T) -> Self {
        Self {
            default: WithDefault(default),
            entries: HashMap::new(),
            x_min: None,
            y_min: None,
            x_max: None,
            y_max: None,
        }
    }

    pub fn get(&self, coord: &Coord) -> T {
        self.entries.get(coord).copied().unwrap_or(self.default.0)
    }

    pub fn get_nesw(&self, center: &Coord) -> [T; 4] {
        [
            self.get(&center.north()),
            self.get(&center.east()),
            self.get(&center.south()),
            self.get(&center.west()),
        ]
    }
}

impl Grid<char, WithDefault<char>> {
    pub fn from_input_default(input: &str, default: char) -> Self {
        let mut grid = Self::new(default);
        for (row, line) in input.trim().lines().enumerate() {
            for (col, c) in line.chars().enumerate() {
                let x = col as i64;
                let y = row as i64;
                grid.insert(Coord::new(x, y), c);
            }
        }
        grid
    }
}

impl Display for Grid<char, WithDefault<char>> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        if self.entries.is_empty() {
            return write!(f, "<empty grid>");
        }

        let mut x_min = i64::MAX;
        let mut x_max = i64::MIN;
        let mut y_min = i64::MAX;
        let mut y_max = i64::MIN;

        for &Coord { x, y } in self.entries.keys() {
            x_min = x_min.min(x);
            x_max = x_max.max(x);
            y_min = y_min.min(y);
            y_max = y_max.max(y);
        }

        for y in y_min..=y_max {
            for x in x_min..=x_max {
                write!(f, "{}", self.get(&Coord::new(x, y)))?;
            }
            writeln!(f)?;
        }

        Ok(())
    }
}

impl<T, D> Grid<T, D>
where
    T: Eq + PartialEq,
{
    pub fn insert(&mut self, coord: Coord, value: T) -> Option<T> {
        self.x_min = Some(self.x_min.unwrap_or(coord.x).min(coord.x));
        self.y_min = Some(self.y_min.unwrap_or(coord.y).min(coord.y));
        self.x_max = Some(self.x_max.unwrap_or(coord.x).max(coord.x));
        self.y_max = Some(self.y_max.unwrap_or(coord.y).max(coord.y));
        self.entries.insert(coord, value)
    }

    pub fn width(&self) -> i64 {
        let (Some(x_min), Some(x_max)) = (self.x_min, self.x_max) else {
            return 0;
        };
        x_max - x_min + 1
    }

    pub fn height(&self) -> i64 {
        let (Some(y_min), Some(y_max)) = (self.y_min, self.y_max) else {
            return 0;
        };
        y_max - y_min + 1
    }

    pub fn x_range(&self) -> Range<i64> {
        let (Some(x_min), Some(x_max)) = (self.x_min, self.x_max) else {
            return 0..0;
        };
        x_min..x_max + 1
    }

    pub fn y_range(&self) -> Range<i64> {
        let (Some(y_min), Some(y_max)) = (self.y_min, self.y_max) else {
            return 0..0;
        };
        y_min..y_max + 1
    }

    pub fn all_coords(&self) -> impl Iterator<Item = &Coord> {
        self.entries.keys()
    }

    pub fn get_coords_with_value(&self, value: T) -> Vec<&Coord> {
        let mut matching = Vec::new();
        for (coord, t) in self.entries.iter() {
            if *t == value {
                matching.push(coord);
            }
        }
        matching
    }
}
