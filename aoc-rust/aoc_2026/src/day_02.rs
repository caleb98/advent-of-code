use std::collections::HashMap;

fn to_val(c: char) -> i64 {
    match c {
        'r' => 0,
        'o' => 1,
        'y' => 2,
        'g' => 3,
        'b' => 4,
        'v' => 5,
        _ => panic!("unrecognized character '{c}'"),
    }
}

fn distance(pos: char, target: char) -> i64 {
    if pos == target {
        6
    } else {
        (to_val(target) - to_val(pos)).rem_euclid(6)
    }
}

pub fn part_one(input: &str) {
    let mut dist = 0;
    let mut pos = 'r';
    for next in input.trim().chars() {
        let x = distance(pos, next);
        println!("{x}");
        dist += distance(pos, next);
        pos = next;
    }
    println!("{dist}");
}

pub fn part_two(input: &str) {
    let mut counts = HashMap::new();
    let mut len = 0;
    for c in input.trim().chars() {
        *counts.entry(c).or_insert(0u64) += 1u64;
        len += 1;
    }

    let mut dist = 0;
    let mut pos = 'r';
    for _ in 0..len {
        let (&next, count) = counts
            .iter_mut()
            .max_by_key(|&(&c, _)| distance(pos, c))
            .unwrap();

        dist += distance(pos, next);
        *count -= 1;

        if *count == 0 {
            counts.remove(&next);
        }

        pos = next;
    }

    println!("{dist}");
}
