use std::{env, error::Error, fs, io, path::Path};

use crate::solver::Solver;

pub mod coord;
pub mod grid;
pub mod input;
pub mod pathfind;
pub mod solver;

pub fn read_from_stdin() -> io::Result<String> {
    let mut input = String::new();
    for line in io::stdin().lines() {
        let line = format!("{}\n", line?);
        input.push_str(&line);
    }
    Ok(input)
}

pub fn read_from_puzzle_input(year: &str, day: &str) -> io::Result<String> {
    let path = format!("./puzzle-inputs/{year}/{day}");
    let path = Path::new(&path);
    let path = std::path::absolute(path)?;

    if !path.exists() {
        panic!("Puzzle input does not exist: {}", path.to_string_lossy());
    }

    fs::read_to_string(path)
}

pub fn solve(year: &str, mut solvers: Vec<Box<dyn Solver>>) -> Result<(), Box<dyn Error>> {
    let args: Vec<String> = env::args().collect();
    let [_, day] = args.as_slice() else {
        println!("Usage: {} <day>", args[0]);
        return Ok(());
    };

    let solver = solvers
        .get_mut(day.trim_end_matches("_test").parse::<usize>()? - 1)
        .ok_or(format!("No solver found for day {day}"))?;

    let input = read_from_puzzle_input(year, day)?;

    println!("=== Solving  Part 1 ===");
    solver.part_one(&input);
    println!("=== Finished Part 1 ===\n");
    println!("=== Solving  Part 2 ===");
    solver.part_two(&input);
    println!("=== Finished Part 2 ===\n");

    Ok(())
}

#[macro_export]
macro_rules! solve {
    ($y:expr, $($e:expr),+) => {
        $crate::solve(
            $y,
            vec![
                $(Box::<dyn $crate::solver::Solver>::from($e)),+
            ]
        )
    };
}
