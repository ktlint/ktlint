// The class is not named correctly intentionally, leading to an error that cannot be autocorrected. The offset will of this violation does
// not change when formatting is ran more than once.
// Every code line in this class violates that max line length, and thus results in 3 violations that cannot be autocorrected. But do note
// that the line `val foo1 = "foo"` after fixing the indentation, no longer violates the max line length. As of that the class contains a
// violation which is autocorrect, which will lead to a second format round.
// After the first format round is completed, the code will look as follows:
//     class Bar {
//         val barrrrrrrrrrrrrrr1 =
//             "bar"
//         val foo1 = "foo"
//         val barrrrrrrrrrrrrrr2 =
//             "bar"
//     }
// The second format round should not report the remaining violations which still cannot be autocorrected. Note that the offset of the
// violation for `val barrrrrrrrrrrrrrr2` is changed in the second format round due to wrapping the value of "barrrrrrrrrrrrrrr1".
class Bar {
    val barrrrrrrrrrrrrrr1 = "bar"
        val foo1 = "foo"
    val barrrrrrrrrrrrrrr2 = "bar"
}
