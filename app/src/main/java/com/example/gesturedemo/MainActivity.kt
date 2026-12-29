package com.example.gesturedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.gesturedemo.ui.theme.GestureDemoTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GestureDemoTheme {
                MainScreen(
                    modifier = Modifier.systemBarsPadding()
                )
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {

    var selected by remember { mutableIntStateOf(0) }

    val demos = listOf(
        "Click",
        "Tap / Press",
        "Drag",
        "Pointer Drag",
        "Scrollable",
        "Image Scroll",
        "MultiTouch"
    )

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            demos.forEachIndexed { index, name ->

                Button(
                    onClick = {
                        selected = index
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected == index) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                ) {
                    Text(name)
                }
            }
        }

        HorizontalDivider()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selected) {
                0 -> ClickDemo()
                1 -> TapPressDemo()
                2 -> DragDemo()
                3 -> PointerInputDrag()
                4 -> ScrollableModifier()
                5 -> ScrollModifiers()
                6 -> MultiTouchDemo()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    GestureDemoTheme {
        MainScreen()
    }
}

//клик
@Composable
fun ClickDemo(modifier: Modifier = Modifier) {

    var colorState by remember { mutableStateOf(true) }
    var bgColor by remember { mutableStateOf(Color.Blue) }

    val clickHandler = {
        colorState = !colorState

        bgColor = if (colorState) {
            Color.Blue
        } else {
            Color.DarkGray
        }
    }

    Box(
        modifier
            .clickable { clickHandler() }
            .background(bgColor)
            .size(100.dp)
    )
}

//клики статус
@Composable
fun TapPressDemo(modifier: Modifier = Modifier) {

    var textState by remember {
        mutableStateOf("Waiting ....")
    }

    val tapHandler = { status: String ->
        textState = status
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            Modifier
                .padding(10.dp)
                .background(Color.Blue)
                .size(100.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            tapHandler("onPress Detected")
                        },
                        onDoubleTap = {
                            tapHandler("onDoubleTap Detected")
                        },
                        onLongPress = {
                            tapHandler("onLongPress Detected")
                        },
                        onTap = {
                            tapHandler("onTap Detected")
                        }
                    )
                }
        )

        Spacer(Modifier.height(10.dp))

        Text(textState)
    }
}

//перетаскивание горизонтально
@Composable
fun DragDemo(modifier: Modifier = Modifier) {

    Box(modifier = modifier.fillMaxSize()) {

        var xOffset by remember {
            mutableStateOf(0f)
        }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(xOffset.roundToInt(), 0)
                }
                .size(100.dp)
                .background(Color.Blue)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { distance ->
                        xOffset += distance
                    }
                )
        )
    }
}

//перетаскивание в любых направлениях
@Composable
fun PointerInputDrag(modifier: Modifier = Modifier) {

    Box(modifier = modifier.fillMaxSize()) {

        var xOffset by remember {
            mutableStateOf(0f)
        }

        var yOffset by remember {
            mutableStateOf(0f)
        }

        Box(
            Modifier
                .offset {
                    IntOffset(
                        xOffset.roundToInt(),
                        yOffset.roundToInt()
                    )
                }
                .background(Color.Blue)
                .size(100.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, distance ->
                        change.consume()

                        xOffset += distance.x
                        yOffset += distance.y
                    }
                }
        )
    }
}

//перетаскивание вертикально - скроллбар
@Composable
fun ScrollableModifier(modifier: Modifier = Modifier) {

    var offset by remember {
        mutableStateOf(0f)
    }

    Box(
        modifier
            .fillMaxSize()
            .scrollable(
                orientation = Orientation.Vertical,
                state = rememberScrollableState { distance ->
                    offset += distance
                    distance
                }
            )
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .offset {
                    IntOffset(0, offset.roundToInt())
                }
                .background(Color.Red)
        )
    }
}

//перетаскивание изображения в квадрате
@Composable
fun ScrollModifiers(modifier: Modifier = Modifier) {

    Box(
        modifier = modifier
            .size(200.dp)
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
    ) {
        Image(
            painter = painterResource(R.drawable.vacation),
            contentDescription = "Vacation",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.size(600.dp)
        )
    }
}

//масштабирование двумя пальцами
//@Composable
//fun MultiTouchDemo(modifier: Modifier = Modifier) {
//
//    var scale by remember {
//        mutableStateOf(1f)
//    }
//
//    val state = rememberTransformableState {
//            scaleChange, _, _ ->
//
//        scale *= scaleChange
//    }
//
//    Box(
//        contentAlignment = Alignment.Center,
//        modifier = modifier.fillMaxSize()
//    ) {
//        Box(
//            Modifier
//                .graphicsLayer(
//                    scaleX = scale,
//                    scaleY = scale
//                )
//                .transformable(state = state)
//                .background(Color.Blue)
//                .size(100.dp)
//        )
//    }
//}

//вращение
//@Composable
//fun MultiTouchDemo(modifier: Modifier = Modifier) {
//
//    var scale by remember { mutableStateOf(1f) }
//
//    var angle by remember { mutableStateOf(0f) }
//
//    val state = rememberTransformableState {
//            scaleChange, _, rotationChange ->
//
//        scale *= scaleChange
//        angle += rotationChange
//    }
//
//    Box(
//        contentAlignment = Alignment.Center,
//        modifier = modifier.fillMaxSize()
//    ) {
//        Box(
//            Modifier
//                .graphicsLayer(
//                    scaleX = scale,
//                    scaleY = scale,
//                    rotationZ = angle
//                )
//                .transformable(state = state)
//                .background(Color.Blue)
//                .size(100.dp)
//        )
//    }
//}

//вращение+масштабирование
@Composable
fun MultiTouchDemo(modifier: Modifier = Modifier) {

    var scale by remember { mutableStateOf(1f) }

    var angle by remember { mutableStateOf(0f) }

    var offset by remember {
        mutableStateOf(Offset.Zero)
    }

    val state = rememberTransformableState {
            scaleChange, offsetChange, rotationChange ->

        scale *= scaleChange
        angle += rotationChange
        offset += offsetChange
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .transformable(state = state)
    ) {
        Box(
            Modifier
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    rotationZ = angle,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .background(Color.Blue)
                .size(100.dp)
        )
    }
}