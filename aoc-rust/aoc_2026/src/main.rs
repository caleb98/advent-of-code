use std::{collections::HashMap, error::Error};

use aoc_lib::solve;

mod day_01;
mod day_02;

pub fn main() -> Result<(), Box<dyn Error>> {
    solve!(
        "2026",
        (day_01::part_one, day_01::part_two, HashMap::default()),
        (day_02::part_one, day_02::part_two)
    )
}
