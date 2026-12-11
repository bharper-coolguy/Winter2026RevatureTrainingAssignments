async function sendPost(){
    let postBody = document.getElementById("postBody").value;
    let postTitle = document.getElementById("postTitle").value;
    let body = {title: postTitle, body: postBody, userId: 1}

    let res = await fetch("https://jsonplaceholder.typicode.com/posts",{
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(body)
    })
    let resJson = await res.json();
    console.log(resJson); // The returned id is 101
    console.log(res.status); // The returned status is 201, which means that the request has succeeded and that the post was created.
}