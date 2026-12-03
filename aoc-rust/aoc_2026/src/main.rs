use std::{collections::HashMap, error::Error};

use aoc_lib::solve;

use crate::day_03::TreeData;

mod day_01;
mod day_02;
mod day_03;
mod day_04;

pub fn main() -> Result<(), Box<dyn Error>> {
    solve!(
        "2026",
        (day_01::part_one, day_01::part_two, HashMap::default()),
        (day_02::part_one, day_02::part_two),
        (day_03::part_one, day_03::part_two, TreeData::default()),
        (day_04::part_one, day_04::part_two)
    )
}
