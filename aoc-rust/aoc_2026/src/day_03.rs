use std::collections::HashSet;

type Pos = (i64, i64);

#[derive(Debug, Default)]
pub struct TreeData {
    rows: i64,
    cols: i64,
    trees: HashSet<Pos>,
}

fn count_aligned_squares(top_left: Pos, trees: &HashSet<Pos>, rows: i64, cols: i64) -> i64 {
    if !trees.contains(&top_left) {
        return 0;
    }

    let (row, col) = top_left;
    let mut squares = 0;

    for size in 1..rows.max(cols) {
        let offset_row = row + size;
        let offset_col = col + size;
        if offset_row >= rows || offset_col >= cols {
            break;
        }

        let top_right = (row, offset_col);
        let bot_left = (offset_row, col);
        let bot_right = (offset_row, offset_col);

        let check = HashSet::from([top_right, bot_left, bot_right]);
        if trees.is_superset(&check) {
            squares += 1;
        }
    }

    squares
}

fn count_offset_squares(top_left: Pos, trees: &HashSet<Pos>, rows: i64, cols: i64) -> i64 {
    if !trees.contains(&top_left) {
        return 0;
    }

    let (row, col) = top_left;
    let mut squares = count_aligned_squares(top_left, trees, rows, cols);

    for size in 1..rows.max(cols) {
        for offset in 1..size {
            let forward = size - offset;
            let around = size - forward;

            let top_right = (row + around, col + forward);
            let bot_right = (top_right.0 + forward, top_right.1 - around);
            let bot_left = (bot_right.0 - around, bot_right.1 - forward);

            let check = HashSet::from([top_right, bot_left, bot_right]);
            if trees.is_superset(&check) {
                squares += 1;
            }
        }
    }

    squares
}

pub fn part_one(input: &str, data: &mut TreeData) {
    for (row, line) in input.trim().lines().enumerate() {
        for (col, c) in line.chars().enumerate() {
            if c == '#' {
                data.trees.insert((row as i64, col as i64));
            }

            if col as i64 > data.cols {
                data.cols = col as i64;
            }
        }

        if row as i64 > data.rows {
            data.rows = row as i64;
        }
    }

    data.rows += 1;
    data.cols += 1;

    println!("Rows: {}", data.rows);
    println!("Cols: {}", data.cols);

    let total: i64 = data
        .trees
        .iter()
        .map(|&t| count_aligned_squares(t, &data.trees, data.rows, data.cols))
        .sum();

    println!("{total}");
}

pub fn part_two(_: &str, data: &mut TreeData) {
    let total: i64 = data
        .trees
        .iter()
        .map(|&t| count_offset_squares(t, &data.trees, data.rows, data.cols))
        .sum();

    println!("{total}");
}
