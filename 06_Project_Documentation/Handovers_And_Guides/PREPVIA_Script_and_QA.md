# PREPVIA - 15s Ad: Script, Storyboard and QA

**Spec:** 1080x1920 (9:16), 30 fps, 15.000 s, H.264 + AAC 48 kHz, ~2.5 MB. Music only (no voiceover).
**Audio:** original synthesized track, 120 bpm, every scene cut on a beat. Integrated -15.3 LUFS, peak -5.5 dBFS.

## On-screen script
| Time | Text | Visual |
|---|---|---|
| 0.0-2.0s | Preparing for JEE or NEET? | Logo, JEE and NEET chips pop in |
| 2.0-5.0s | Pick your exam. | Register screen, NEET -> JEE toggle, highlight ring |
| 5.0-8.0s | Learn chapter by chapter. | Home -> Mathematics chapters (slide transition) |
| 8.0-10.5s | PYQs. Mock tests. Mistake Book. | Practice hub |
| 10.5-12.5s | Watch your mastery grow. | Progress screen (54% overall mastery) |
| 12.5-15.0s | PREPVIA - Your Path to Exam Mastery. | End card + CTA "Start your prep today" |

## Notes / assumptions
- CTA is a placeholder with NO link or store badge (none was provided). Replace with the real call to action.
- Screens are cropped from the supplied PDF; all numbers are the demo data in those designs. A "design previews" line is on screen.
- Concept screens (PDF pages 5 and 12) are cut off in the PDF, so they are not used.
- Captions are the on-screen text itself; there is no spoken audio.

## QA
- Duration 15.000 s, 450 frames, A/V in sync (both 15.0 s).
- First frame carries the hook; last frame holds the full end card with CTA.
- Text and key UI inside safe zones (top 180 / bottom 320 / sides 80-150 px); disclaimer sits just above the bottom zone.
- Fixed during QA: empty first frame; dark-corner artifacts in screen slide transition.
- Not done: no real device playback test; no store/link in CTA; no Hindi version.
