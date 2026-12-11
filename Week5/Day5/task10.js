async function showDash(){
    // Get the entered ID
    const id = document.getElementById("userId").value;
    const dashboard = document.getElementById("dashboard");
    // Create all three promises
    const promise1 = new Promise((resolve, reject) =>{
        resolve(fetch(`https://jsonplaceholder.typicode.com/users/${id}`).then((res) => res.json()));
    })
    const promise2 = new Promise((resolve, reject) =>{
        resolve(fetch(`https://jsonplaceholder.typicode.com/posts?userId=${id}`).then((res) => res.json()));
    })
    const promise3 = new Promise((resolve, reject) =>{
        resolve(fetch(`https://jsonplaceholder.typicode.com/todos?userId=${id}`).then((res) => res.json()));
    })
    try {
        console.time();
        Promise.all([promise1, promise2, promise3])
        .then((user) =>{
            console.timeEnd();
            output = "";
            let userName = user[0].name;
            output += `<p>User's name: ${userName}</p>`;
            let userCompany = user[0].company.name;
            output+=`<p>User's company: ${userCompany}</p>`
            let postNum = user[1].length;
            output+=`<p>User has ${postNum} posts.</p>`;

            for (let i = 0; i < 3; i++) {
                let postTitle = user[1][i].title;
                output+=`<p>${i+1}th article title: ${postTitle}`;
            }

            let completedTodos = user[2].filter((x) => x.completed === true).length;
            let totalTodos = user[2].length;
            output += `<p>${completedTodos} of ${totalTodos} completed</p>`;

            dashboard.innerHTML = output;
        })
    } catch (error){
        console.log(error);
    }
}

async function showDashAsync(){
    const id =document.getElementById("userId").value;
    console.time();
    let userInfo = await fetch(`https://jsonplaceholder.typicode.com/users/${id}`).then((res) => res.json());
    let userPosts = await fetch(`https://jsonplaceholder.typicode.com/posts?userId=${id}`).then((res) => res.json());
    let userTodos = await fetch(`https://jsonplaceholder.typicode.com/todos?userId=${id}`).then((res) => res.json());
    console.timeEnd();
}

// Time for Promise.all: 61.764ms
// Time for 3x await: 152.321ms