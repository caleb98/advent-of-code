use std::{collections::HashMap, error::Error};

use aoc_lib::solve;

use crate::{day_03::TreeData, day_06::WireData};

mod day_01;
mod day_02;
mod day_03;
mod day_04;
mod day_05;
mod day_06;
mod day_07;
mod day_08;
mod day_09;
mod day_10;

pub fn main() -> Result<(), Box<dyn Error>> {
    solve!(
        "2026",
        (day_01::part_one, day_01::part_two, HashMap::default()),
        (day_02::part_one, day_02::part_two),
        (day_03::part_one, day_03::part_two, TreeData::default()),
        (day_04::part_one, day_04::part_two),
        (day_05::part_one, day_05::part_two),
        (day_06::part_one, day_06::part_two, WireData::default()),
        (day_07::part_one, day_07::part_two, HashMap::default()),
        (day_08::part_one, day_08::part_two),
        (day_09::part_one,),
        (day_10::part_one,)
    )
}
