use std::collections::HashMap;

fn walk_down(target: i64) -> i64 {
    let mut i = 0;
    let mut n = 0;
    while n < target {
        i += 1;
        n += i;
    }
    i
}

fn sumn(n: i64) -> i64 {
    (n * (n + 1)) / 2
}

pub fn part_one(input: &str) {
    let lines: Vec<_> = input.trim().lines().collect();
    let [seed, start, len] = lines[..] else {
        panic!("Invalid input.");
    };

    let (_, seed) = seed.split_once(": ").unwrap();
    let (_, start) = start.split_once(": ").unwrap();
    let (_, len) = len.split_once(": ").unwrap();

    let start = start.parse::<usize>().unwrap();
    let len = len.parse::<usize>().unwrap();

    let mut current = seed.to_string();
    let mut n = 1;
    let required_len = start + len;
    println!("{current}");
    while current.len() < required_len {
        let append = current[n - 1..(n - 1) + n]
            .chars()
            .rev()
            .collect::<String>();
        current.push_str(&append);
        n += 1;
        println!("{current}");
    }

    println!();
    let password = &current[start - 1..(start - 1) + len];
    println!("{password}");
}

pub fn part_two(input: &str) {
    let lines: Vec<_> = input.trim().lines().collect();
    let [seed, start, len] = lines[..] else {
        panic!("Invalid input.");
    };

    let (_, seed) = seed.split_once(": ").unwrap();
    let (_, start) = start.split_once(": ").unwrap();
    let (_, len) = len.split_once(": ").unwrap();

    let start = start.parse::<i64>().unwrap() + 100000000000000;
    let len = len.parse::<i64>().unwrap();

    let mut password = String::new();
    let seed_chars = seed.chars().collect::<Vec<_>>();
    for i in start..start + len {
        // The input uses indexes starting from 1, so subtract 1 here to offset.
        let mut current = i - 1;
        while current >= seed.len() as i64 {
            // How far past the length of the seed the current position is
            let above = 1 + current - seed.len() as i64;
            // In the sum of 1..n, the minimum n to reach above
            let down = walk_down(above);
            // The start index within the password where the segment containing
            // the current character pulls from
            let below = down - 1;
            // The position of the current character within its segment
            let within = above - sumn(below) - 1;
            // The position of the current character within the mapping below
            // segment
            let reduced = below + (down - 1 - within);
            // Update the current position to the computed reduced value
            current = reduced;
        }

        password.push(seed_chars[current as usize]);
    }

    println!("{password}");
}
