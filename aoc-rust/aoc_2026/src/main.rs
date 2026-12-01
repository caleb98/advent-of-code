use std::{collections::HashMap, error::Error};

use aoc_lib::solve;

fn solve_part_one(input: String, counts: &mut HashMap<String, i64>) {
    for line in input.lines() {
        let count = counts.entry(line.to_string()).or_default();
        *count += 1;
    }

    let mut counts: Vec<_> = counts.iter().collect();
    counts.sort_by_key(|(_, count)| -*count);
    let counts = &counts[..3];

    println!("Top three ID:");
    for (id, count) in counts {
        println!("\t{id}: {count}")
    }

    let product: i64 = counts
        .iter()
        .filter_map(|(id, _)| id.parse::<i64>().ok())
        .product();

    println!("\nProduct: {product}");
}

fn solve_part_two(input: String, counts: &mut HashMap<String, i64>) {
    let mut counts: Vec<_> = counts.iter().collect();
    counts.sort_by_key(|(_, count)| *count);
    let counts = &counts[..3];

    println!("Bottom three ID:");
    for (id, count) in counts {
        println!("\t{id}: {count}")
    }

    let product: i64 = counts
        .iter()
        .filter_map(|(id, _)| id.parse::<i64>().ok())
        .product();

    println!("\nProduct: {product}");
}

pub fn main() -> Result<(), Box<dyn Error>> {
    solve!((solve_part_one, solve_part_two, HashMap::default()))
}
