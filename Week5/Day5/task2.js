function isValidJSON(text) {
    console.log(`Testing whether ${text} is valid JSON...`);
    try {
        let str = JSON.parse(text);
        return true;
    } catch (error) {
        console.log(error);
        return false;
    }
}

// Valid JSON
console.log(isValidJSON('{"name": "Asha", "age": 25}'));
console.log()

// Invalid JSON, seems that "" are required
console.log(isValidJSON("{'name': 'Asha'}"));
console.log()

// Invalid JSON, extra comma at the end means that parser expects another property
console.log(isValidJSON('{"name": "Asha", "age": 25,}'));
console.log()

// Valid JSON, somewhat surprisingly
console.log(isValidJSON('[1, 2, 3]'));
console.log()

// Invalid JSON, property name needs to be surrounded by ""
console.log(isValidJSON('{name: "Asha"}'));