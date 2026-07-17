# Third-Party Notices

This document identifies the principal upstream components and data sources associated with Flower Identifier Android. It is informational and is not a substitute for the complete license texts distributed by upstream projects.

The repository's MIT License applies to original source code owned by Alireza Zaeri and Fatemeh Sabourinia. It does not replace or broaden licenses, terms, trademarks, or other rights that apply to dependencies, pretrained components, datasets, models, or media.

## AndroidX and Jetpack Compose

**Purpose:** Android application foundations, Activity APIs, lifecycle integration, ViewModel support, Compose UI, Material 3, icons, testing, and `ExifInterface`.

- Source: https://github.com/androidx/androidx
- Upstream license: Apache License 2.0 for the applicable AndroidX components

AndroidX and Jetpack Compose components remain subject to their upstream notices and license terms. `ExifInterface` is part of AndroidX and is used for image orientation handling.

## Kotlin

**Purpose:** Application language, compiler plugin, and Kotlin runtime support.

- Source: https://github.com/JetBrains/kotlin
- Upstream license: Apache License 2.0

Kotlin remains subject to its upstream license and notices.

## TensorFlow Lite and TensorFlow Lite Support

**Purpose:** On-device model loading, tensor validation, image processing support, and inference.

- TensorFlow source: https://github.com/tensorflow/tensorflow
- TensorFlow Lite Support source: https://github.com/tensorflow/tflite-support
- Upstream license: Apache License 2.0 for the referenced projects

The packaged TensorFlow Lite libraries and their transitive components remain subject to applicable upstream license and notice files.

## MobileNetV2 and ImageNet pretraining context

**Purpose:** MobileNetV2 is the neural network architecture used by the packaged 102-class flower model. The training workflow used an ImageNet-pretrained MobileNetV2 backbone before flower-specific fine-tuning.

- TensorFlow Models source: https://github.com/tensorflow/models
- Keras MobileNetV2 documentation: https://keras.io/api/applications/mobilenet/#mobilenetv2-function
- ImageNet: https://www.image-net.org/
- TensorFlow Models code license: Apache License 2.0

Licensing of source code does not automatically grant additional rights to ImageNet data, pretrained weights, trademarks, or other upstream material. Their applicable terms remain in effect.

## Flower classification model

**Purpose:** The packaged `mobilenetv2_optimized.tflite` file performs 102-class flower recognition.

- Training project: https://github.com/alirezazaeri/flower-classification
- Training project source-code license: MIT License

The model was trained as part of the separate Flower Classification project. The Android repository's MIT License does not by itself relicense upstream pretrained weights, source datasets, or other third-party material incorporated into or used to produce the model beyond their applicable terms.

## Oxford 102 Flowers dataset

**Purpose:** Dataset used by the separate training project for flower classification.

- Official source: https://www.robots.ox.ac.uk/~vgg/data/flowers/102/
- Authors: Maria-Elena Nilsback and Andrew Zisserman
- Reference: M.-E. Nilsback and A. Zisserman, "Automated Flower Classification over a Large Number of Classes," 2008

The Android repository does not include Oxford 102 Flowers dataset images. The repository's MIT License does not relicense the Oxford dataset or images collected from their original sources. Users must review and follow the terms supplied by the dataset provider and any underlying image rights holders.

## Gradle and Android build tooling

**Purpose:** Reproducible project configuration and local Android builds.

- Gradle source: https://github.com/gradle/gradle
- Android Gradle Plugin source: https://android.googlesource.com/platform/tools/base/
- Upstream license: Apache License 2.0 for the applicable source distributions

The included Gradle wrapper and Android build tooling remain subject to their upstream terms and notices.

## JUnit 4

**Purpose:** Local unit testing.

- Source: https://github.com/junit-team/junit4
- Upstream license: Eclipse Public License 1.0

JUnit remains subject to its upstream license.

## Published application images and branding

The files under `docs/images/google-play/` reproduce screenshots publicly displayed on the official Google Play listing for this application. The file under `docs/images/branding/` is the approved application logo. These documentation and branding files are not automatically licensed as source code under the repository's MIT License. Google Play names and marks remain the property of Google and are used only to identify the public listing.

## No dataset redistribution

No Oxford dataset image archive, ImageNet data, or other training dataset is included in this Android repository. Anyone reproducing model training must obtain datasets from their official sources and evaluate the applicable terms independently.
