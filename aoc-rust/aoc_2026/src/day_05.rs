use std::{collections::HashSet, error::Error};

#[derive(Debug)]
enum Button {
    Digit(i64),
    Mult(i64),
    Div(i64),
    Switch(char, char),
    Oct,
    Bksp,
}

impl Button {
    fn apply(&self, seq: &str) -> String {
        match *self {
            Button::Bksp if seq.len() == 1 => seq.to_string(),
            Button::Bksp => (&seq[..seq.len() - 1]).to_string(),
            Button::Digit(d) => format!("{seq}{d}"),
            Button::Mult(n) => {
                let value = seq.parse::<i64>().unwrap();
                (value * n).to_string()
            }
            Button::Div(n) => {
                let value = seq.parse::<i64>().unwrap();
                (value / n).to_string()
            }
            Button::Oct => {
                let value = seq.parse::<i64>().unwrap();
                format!("{value:o}")
            }
            Button::Switch(from, to) => seq.replace(from, &to.to_string()),
        }
    }
}

impl TryFrom<&str> for Button {
    type Error = Box<dyn Error>;

    fn try_from(value: &str) -> Result<Self, Self::Error> {
        match value {
            "oct" => Ok(Self::Oct),
            "bksp" => Ok(Self::Bksp),
            _ if value.starts_with("/") => {
                let amount = (&value[1..]).chars().collect::<String>().parse::<i64>()?;
                Ok(Self::Div(amount))
            }
            _ if value.starts_with("*") => {
                let amount = (&value[1..]).chars().collect::<String>().parse::<i64>()?;
                Ok(Self::Mult(amount))
            }
            _ if value.contains("->") => {
                let (lhs, rhs) = value
                    .split_once("->")
                    .ok_or::<String>(format!("Bad switch: {value}").into())?;

                match (lhs.as_bytes(), rhs.as_bytes()) {
                    ([a @ b'0'..=b'9'], [b @ b'0'..=b'9']) => {
                        Ok(Self::Switch(*a as char, *b as char))
                    }
                    _ => Err(format!("Bad switch: {value}").into()),
                }
            }
            _ => {
                let chars = value.chars().collect::<Vec<_>>();
                if chars.len() != 1 || !chars[0].is_ascii_digit() {
                    Err(format!("Invalid digit: {}", value).into())
                } else {
                    Ok(Self::Digit(value.parse()?))
                }
            }
        }
    }
}

fn collect_numbers(current: &str, buttons: &Vec<Button>, remaining: i64) -> HashSet<i64> {
    if remaining == 0 {
        if current.is_empty() {
            return HashSet::new();
        } else {
            return HashSet::from([current.parse().unwrap()]);
        }
    }

    let mut all = HashSet::new();
    for button in buttons {
        let next = button.apply(current);
        all.extend(collect_numbers(&next, buttons, remaining - 1));
    }
    all
}

fn collect_all_numbers(current: &str, buttons: &Vec<Button>, visited: &mut HashSet<i64>) {
    for button in buttons {
        let next = button.apply(current);
        let next_val = next.parse::<i64>().unwrap();
        if !visited.contains(&next_val) && next.len() <= 4 {
            visited.insert(next_val);
            collect_all_numbers(&next, buttons, visited);
        }
    }
}

pub fn part_one(input: &str) {
    let buttons: Vec<_> = input
        .trim()
        .lines()
        .collect::<String>()
        .split(" ")
        .map(|b| Button::try_from(&b[1..b.len() - 1]).unwrap())
        .collect();

    println!("{buttons:#?}\n");
    let mut numbers = collect_numbers("0", &buttons, 3)
        .into_iter()
        .collect::<Vec<_>>();

    numbers.sort();

    println!("{numbers:?}");
    println!("Sum: {}", numbers.iter().sum::<i64>());
}

pub fn part_two(input: &str) {
    let buttons: Vec<_> = input
        .trim()
        .lines()
        .collect::<String>()
        .split(" ")
        .map(|b| Button::try_from(&b[1..b.len() - 1]).unwrap())
        .collect();

    let mut numbers = HashSet::new();
    collect_all_numbers("0", &buttons, &mut numbers);
    let numbers = numbers.into_iter().collect::<Vec<_>>();

    println!("Sum: {}", numbers.iter().sum::<i64>());
}
